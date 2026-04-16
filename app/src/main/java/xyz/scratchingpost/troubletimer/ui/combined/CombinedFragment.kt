package xyz.scratchingpost.troubletimer.ui.combined

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import xyz.scratchingpost.troubletimer.R
import xyz.scratchingpost.troubletimer.databinding.FragmentCombinedBinding
import xyz.scratchingpost.troubletimer.ui.husk.HuskViewModel
import xyz.scratchingpost.troubletimer.ui.keg.KegViewModel

class CombinedFragment : Fragment() {

    private var _binding: FragmentCombinedBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var huskViewModel: HuskViewModel
    private lateinit var kegViewModel: KegViewModel
    private var flashAnimation: Animation? = null
    
    private val handler = Handler(Looper.getMainLooper())
    private val refreshRunnable = object : Runnable {
        override fun run() {
            if (_binding != null) {
                updateKegTimers()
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
        huskViewModel = ViewModelProvider(requireActivity()).get(HuskViewModel::class.java)
        kegViewModel = ViewModelProvider(requireActivity()).get(KegViewModel::class.java)
        _binding = FragmentCombinedBinding.inflate(inflater, container, false)

        // Force Cobalt mode (80s) for combined view
        huskViewModel.setCobalt(true)

        // Husk logic
        binding.buttonHusk.setOnClickListener {
            huskViewModel.startTimer()
        }
        huskViewModel.timeLeft.observe(viewLifecycleOwner) { millis ->
            val seconds = (millis / 1000).toInt()
            if (huskViewModel.isRunning.value == true) {
                binding.buttonHusk.text = seconds.toString()
                updateHuskButtonState(millis)
            } else {
                stopFlashing()
                binding.buttonHusk.text = getString(R.string.husk_timer_button_idle)
                binding.buttonHusk.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.timer_idle))
            }
        }

        // Keg logic
        binding.buttonStartRun.setOnClickListener {
            kegViewModel.toggleRun()
        }
        binding.buttonMarkKeg.setOnClickListener {
            kegViewModel.markKeg()
        }
        kegViewModel.isRunning.observe(viewLifecycleOwner) { isRunning ->
            binding.buttonStartRun.text = if (isRunning) getString(R.string.keg_finish_run) else getString(R.string.keg_start_run)
        }
        kegViewModel.despawns.observe(viewLifecycleOwner) { despawns ->
            binding.kegGraph.setDespawns(despawns)
            updateKegTimers()
        }

        // Common clear
        binding.buttonCombinedClear.setOnClickListener {
            huskViewModel.reset()
            kegViewModel.reset()
        }

        // Keyboard shortcuts
        binding.root.isFocusableInTouchMode = true
        binding.root.requestFocus()
        binding.root.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN) {
                when (keyCode) {
                    KeyEvent.KEYCODE_SPACE -> {
                        huskViewModel.startTimer()
                        true
                    }
                    KeyEvent.KEYCODE_ENTER -> {
                        kegViewModel.toggleRun()
                        true
                    }
                    KeyEvent.KEYCODE_1 -> {
                        kegViewModel.markKeg()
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

    private fun updateKegTimers() {
        val now = System.currentTimeMillis()
        val despawns = kegViewModel.despawns.value ?: emptyList()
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

    private fun updateHuskButtonState(millis: Long) {
        if (millis <= 15000) {
            binding.buttonHusk.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.timer_warning))
            startFlashing()
        } else {
            stopFlashing()
            binding.buttonHusk.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.timer_running))
        }
    }

    private fun startFlashing() {
        if (flashAnimation == null) {
            flashAnimation = AlphaAnimation(1.0f, 0.3f).apply {
                duration = 250
                repeatMode = Animation.REVERSE
                repeatCount = Animation.INFINITE
            }
            binding.buttonHusk.startAnimation(flashAnimation)
        }
    }

    private fun stopFlashing() {
        binding.buttonHusk.clearAnimation()
        flashAnimation = null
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