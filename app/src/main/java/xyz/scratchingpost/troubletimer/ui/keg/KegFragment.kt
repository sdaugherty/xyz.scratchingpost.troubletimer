package xyz.scratchingpost.troubletimer.ui.keg

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import xyz.scratchingpost.troubletimer.R
import xyz.scratchingpost.troubletimer.databinding.FragmentKegBinding

class KegFragment : Fragment() {

    private var _binding: FragmentKegBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: KegViewModel
    private val handler = Handler(Looper.getMainLooper())
    private val refreshRunnable = object : Runnable {
        override fun run() {
            if (_binding != null) {
                updateTimers()
                binding.kegGraph.invalidate()
                handler.postDelayed(this, 1000)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(requireActivity()).get(KegViewModel::class.java)
        _binding = FragmentKegBinding.inflate(inflater, container, false)

        binding.buttonStartRun.setOnClickListener {
            viewModel.toggleRun()
        }

        binding.buttonMarkKeg.setOnClickListener {
            viewModel.markKeg()
        }

        binding.buttonKegClear.setOnClickListener {
            viewModel.reset()
        }

        viewModel.isRunning.observe(viewLifecycleOwner) { isRunning ->
            binding.buttonStartRun.text = if (isRunning) getString(R.string.keg_finish_run) else getString(R.string.keg_start_run)
        }

        viewModel.despawns.observe(viewLifecycleOwner) { despawns ->
            binding.kegGraph.setDespawns(despawns)
            updateTimers()
        }

        binding.root.isFocusableInTouchMode = true
        binding.root.requestFocus()
        binding.root.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN) {
                when (keyCode) {
                    KeyEvent.KEYCODE_ENTER -> {
                        viewModel.toggleRun()
                        true
                    }
                    KeyEvent.KEYCODE_1 -> {
                        viewModel.markKeg()
                        true
                    }
                    else -> false
                }
            } else {
                false
            }
        }

        return binding.root
    }

    private fun updateTimers() {
        val now = System.currentTimeMillis()
        val despawns = viewModel.despawns.value ?: emptyList()
        val upcoming = despawns.filter { it > now }

        if (upcoming.isEmpty()) {
            binding.textNextDespawn.text = getString(R.string.keg_next_despawn_empty)
            binding.textNextDespawn.setBackgroundColor(0)
            binding.textAllClear.text = getString(R.string.keg_all_clear_empty)
        } else {
            val nextTime = upcoming.first()
            val lastTime = upcoming.last()
            
            val nextSeconds = (nextTime - now) / 1000
            val clearSeconds = (lastTime - now) / 1000

            binding.textNextDespawn.text = getString(R.string.keg_next_despawn, nextSeconds)
            binding.textAllClear.text = getString(R.string.keg_all_clear, formatTime(clearSeconds))

            if (nextSeconds >= 45) {
                binding.textNextDespawn.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.timer_running))
            } else {
                binding.textNextDespawn.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.timer_idle))
            }
        }
    }

    private fun formatTime(seconds: Long): String {
        val m = seconds / 60
        val s = seconds % 60
        return "%d:%02d".format(m, s)
    }

    override fun onResume() {
        super.onResume()
        handler.post(refreshRunnable)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(refreshRunnable)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}