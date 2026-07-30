package org.ocfd.gpsreceiver
import android.content.*
import androidx.core.content.ContextCompat
class BootReceiver:BroadcastReceiver(){override fun onReceive(c:Context,i:Intent){if(c.getSharedPreferences(GpsReceiveService.PREFS,Context.MODE_PRIVATE).getBoolean(GpsReceiveService.KEY_ENABLED,false))try{ContextCompat.startForegroundService(c,Intent(c,GpsReceiveService::class.java))}catch(_:Exception){}}}
