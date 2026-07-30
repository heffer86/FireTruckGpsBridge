package org.ocfd.gpstransmitter

import android.Manifest
import android.app.*
import android.content.Intent
import android.content.pm.PackageManager
import android.location.*
import android.os.*
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import java.net.*
import java.util.concurrent.Executors

class GpsTransmitService : Service(), LocationListener {
 companion object { const val CHANNEL="gps_tx"; const val PORT=42424; const val PREFS="gps_tx"; const val KEY_ENABLED="enabled" }
 private val io=Executors.newSingleThreadExecutor(); private var socket:DatagramSocket?=null
 private lateinit var lm:LocationManager
 override fun onCreate(){ super.onCreate(); createChannel(); startForeground(10,notification("Waiting for GPS…")); lm=getSystemService(LocationManager::class.java); socket=DatagramSocket().apply{broadcast=true; reuseAddress=true} }
 override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int{
  getSharedPreferences(PREFS,MODE_PRIVATE).edit().putBoolean(KEY_ENABLED,true).apply()
  if(ActivityCompat.checkSelfPermission(this,Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED){
   lm.requestLocationUpdates(LocationManager.GPS_PROVIDER,1000L,0f,this,Looper.getMainLooper())
  } else stopSelf()
  return START_STICKY
 }
 override fun onLocationChanged(loc:Location){
  val bytes=loc.toPacket(); io.execute {
   try { socket?.send(DatagramPacket(bytes,bytes.size,InetAddress.getByName("255.255.255.255"),PORT));
    val text="${"%.6f".format(loc.latitude)}, ${"%.6f".format(loc.longitude)} • ±${loc.accuracy.toInt()} m"
    getSystemService(NotificationManager::class.java).notify(10,notification(text))
   } catch(_:Exception){}
  }
 }
 override fun onDestroy(){ try{lm.removeUpdates(this)}catch(_:Exception){}; socket?.close(); io.shutdownNow(); super.onDestroy() }
 override fun onBind(intent:Intent?)=null
 private fun notification(text:String)=NotificationCompat.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.ic_menu_mylocation).setContentTitle("Transmitting phone GPS").setContentText(text).setOngoing(true).setContentIntent(PendingIntent.getActivity(this,0,Intent(this,MainActivity::class.java),PendingIntent.FLAG_IMMUTABLE)).build()
 private fun createChannel(){ if(Build.VERSION.SDK_INT>=26)getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(CHANNEL,"GPS transmitter",NotificationManager.IMPORTANCE_LOW)) }
}
