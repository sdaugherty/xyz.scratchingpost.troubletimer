package xyz.scratchingpost.troubletimer.ui.husk

import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class HuskViewModel : ViewModel() {

    private val _timeLeft = MutableLiveData<Long>(0)
    val timeLeft: LiveData<Long> = _timeLeft

    private val _isRunning = MutableLiveData<Boolean>(false)
    val isRunning: LiveData<Boolean> = _isRunning

    private val _isCobalt = MutableLiveData<Boolean>(false)
    val isCobalt: LiveData<Boolean> = _isCobalt

    private var timer: CountDownTimer? = null
    private val handler = Handler(Looper.getMainLooper())
    private val autoResetRunnable = Runnable { reset() }

    init {
        scheduleAutoReset()
    }

    private fun scheduleAutoReset() {
        handler.removeCallbacks(autoResetRunnable)
        handler.postDelayed(autoResetRunnable, 20 * 60 * 1000) // 20 minutes
    }

    fun setCobalt(cobalt: Boolean) {
        _isCobalt.value = cobalt
    }

    fun startTimer() {
        scheduleAutoReset()
        timer?.cancel()
        _isRunning.value = true
        val duration = if (_isCobalt.value == true) 80000L else 90000L
        timer = object : CountDownTimer(duration, 100) {
            override fun onTick(millisUntilFinished: Long) {
                _timeLeft.value = millisUntilFinished
            }

            override fun onFinish() {
                _timeLeft.value = 0
                _isRunning.value = false
            }
        }.start()
    }

    fun reset() {
        timer?.cancel()
        _timeLeft.value = 0
        _isRunning.value = false
        scheduleAutoReset()
    }

    override fun onCleared() {
        super.onCleared()
        timer?.cancel()
        handler.removeCallbacks(autoResetRunnable)
    }
}