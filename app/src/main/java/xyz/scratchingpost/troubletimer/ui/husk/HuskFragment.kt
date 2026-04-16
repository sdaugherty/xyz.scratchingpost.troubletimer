package xyz.scratchingpost.troubletimer.ui.husk

import android.os.Bundle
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
import xyz.scratchingpost.troubletimer.databinding.FragmentHuskBinding

class HuskFragment : Fragment() {

    private var _binding: FragmentHuskBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: HuskViewModel
    private var flashAnimation: Animation? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(requireActivity()).get(HuskViewModel::class.java)
        _binding = FragmentHuskBinding.inflate(inflater, container, false)

        binding.buttonHusk.setOnClickListener {
            viewModel.startTimer()
        }

        binding.buttonHuskClear.setOnClickListener {
            viewModel.reset()
        }

        binding.toggleGroupHusk.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                viewModel.setCobalt(checkedId == R.id.button_mode_cobalt)
            }
        }

        // Initialize toggle state from ViewModel
        if (viewModel.isCobalt.value == true) {
            binding.toggleGroupHusk.check(R.id.button_mode_cobalt)
        } else {
            binding.toggleGroupHusk.check(R.id.button_mode_other)
        }

        viewModel.timeLeft.observe(viewLifecycleOwner) { millis ->
            val seconds = (millis / 1000).toInt()
            if (viewModel.isRunning.value == true) {
                binding.buttonHusk.text = seconds.toString()
                updateButtonState(millis)
            } else {
                stopFlashing()
                binding.buttonHusk.text = getString(R.string.husk_timer_button_idle)
                binding.buttonHusk.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.timer_idle))
            }
        }

        binding.root.isFocusableInTouchMode = true
        binding.root.requestFocus()
        binding.root.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_SPACE) {
                viewModel.startTimer()
                true
            } else {
                false
            }
        }

        return binding.root
    }

    private fun updateButtonState(millis: Long) {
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}