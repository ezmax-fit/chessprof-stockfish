package com.loloof64.reactnativestockfish

import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.module.annotations.ReactModule
import com.facebook.react.modules.core.DeviceEventManagerModule

import kotlinx.coroutines.*

@ReactModule(name = ReactNativeStockfishModule.NAME)
class ReactNativeStockfishModule(reactContext: ReactApplicationContext) :
  NativeReactNativeStockfishSpec(reactContext) {

  private val mainCoroutineScope = CoroutineScope(Dispatchers.Default)
  private val outputReaderCoroutineScope = CoroutineScope(Dispatchers.Default)
  private val errorReaderCoroutineScope = CoroutineScope(Dispatchers.Default)

  external fun main()
  external fun stdoutRead(): String?
  external fun stderrRead(): String?
  external fun stdinWrite(command: String)


  override fun getName(): String {
    return NAME
  }

  init {
    System.loadLibrary("react-native-stockfish")
  }

  override fun stockfishLoop() {
    val delayTimeMs = 100L
    mainCoroutineScope.launch { 
      delay(delayTimeMs)
      main()
    }
    outputReaderCoroutineScope.launch {
      while (true) {
        val reactIsNotReady = reactApplicationContext.currentActivity == null
        if (reactIsNotReady) {
          delay(delayTimeMs)
          continue
        }
        val output = stdoutRead()
        if (output == null) {
          delay(10L)
          continue
        }
        // ChessProf (30/11/2026): entrega o pedaço e já lê o próximo (antes: 100 ms de espera por pedaço = fila de
        // segundos); o motor manda PEDAÇOS de linha — quem lê junta e separa pelo "\n"
        reactApplicationContext
          .getJSModule(DeviceEventManagerModule.RCTDeviceEventEmitter::class.java)
          .emit("stockfish-output", output)
      }
    }
    errorReaderCoroutineScope.launch {
      while (true) {
        val reactIsNotReady = reactApplicationContext.currentActivity == null
        if (reactIsNotReady) {
          delay(delayTimeMs)
          continue
        }
        val output = stderrRead()
        if (output == null) {
          delay(delayTimeMs)
          continue
        }
        reactApplicationContext
          .getJSModule(DeviceEventManagerModule.RCTDeviceEventEmitter::class.java)
          .emit("stockfish-error", output)
        delay(delayTimeMs)
      }
    }
  }

  override fun sendCommandToStockfish(command: String) {
    stdinWrite(command)
  }

  override fun stopStockfish() {
    outputReaderCoroutineScope.cancel()
    errorReaderCoroutineScope.cancel()
    sendCommandToStockfish("quit\n")
  }

  companion object {
    const val NAME = "ReactNativeStockfish"
  }
}
