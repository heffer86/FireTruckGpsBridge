package org.ocfd.gpstransmitter
import android.content.*
class BootReceiver:BroadcastReceiver(){override fun onReceive(c:Context,i:Intent){
 // Android 14 may block a location foreground service started from boot. The preference is retained;
 // opening the app once after a full phone reboot restarts it safely.
}}
