package xyz.scratchingpost.troubletimer.ui.keg

import android.os.Handler
import android.os.Looper
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class KegViewModel : ViewModel() {

    private val _despawns = MutableLiveData<List<Long>>(emptyList())
    val despawns: LiveData<List<Long>> = _despawns

    private val _isRunning = MutableLiveData<Boolean>(false)
    val isRunning: LiveData<Boolean> = _isRunning

    private var runStartTime: Long = 0
    private val handler = Handler(Looper.getMainLooper())
    private val autoResetRunnable = Runnable { reset() }

    init {
        scheduleAutoReset()
    }

    private fun scheduleAutoReset() {
        handler.removeCallbacks(autoResetRunnable)
        handler.postDelayed(autoResetRunnable, 20 * 60 * 1000) // 20 minutes
    }

    fun toggleRun() {
        scheduleAutoReset()
        if (_isRunning.value == true) {
            finishRun()
        } else {
            startRun()
        }
    }

    private fun startRun() {
        runStartTime = System.currentTimeMillis()
        _isRunning.value = true
    }

    private fun finishRun() {
        val endTime = System.currentTimeMillis()
        _isRunning.value = false
        val despawnTime = endTime + 120000 // 2 minutes later
        val newDespawns = _despawns.value?.toMutableList() ?: mutableListOf()
        // Adding 20 kegs for a group run
        repeat(20) {
            newDespawns.add(despawnTime)
        }
        _despawns.value = newDespawns.sorted()
    }

    fun markKeg() {
        scheduleAutoReset()
        val despawnTime = System.currentTimeMillis() + 120000
        val newDespawns = _despawns.value?.toMutableList() ?: mutableListOf()
        newDespawns.add(despawnTime)
        _despawns.value = newDespawns.sorted()
    }

    fun reset() {
        _despawns.value = emptyList()
        _isRunning.value = false
        scheduleAutoReset()
    }
}