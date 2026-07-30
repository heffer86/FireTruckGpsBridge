package org.ocfd.gpsreceiver
import android.app.*
import android.content.*
import android.location.*
import android.os.*
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import org.json.JSONObject
import java.net.DatagramSocket
import java.util.concurrent.Executors

class GpsReceiveService:Service(){
 companion object{const val CHANNEL="gps_rx";const val PORT=42424;const val PREFS="gps_rx";const val KEY_ENABLED="enabled";const val PROVIDER="gps"}
 private val io=Executors.newSingleThreadExecutor();@Volatile private var running=true;private lateinit var lm:LocationManager
 override fun onCreate(){super.onCreate();createChannel();startForeground(20,note("Waiting for Pixel…"));lm=getSystemService(LocationManager::class.java);setupProvider()}
 override fun onStartCommand(i:Intent?,f:Int,id:Int):Int{getSharedPreferences(PREFS,MODE_PRIVATE).edit().putBoolean(KEY_ENABLED,true).apply();running=true;io.execute{listen()};return START_STICKY}
 private fun setupProvider(){try{lm.addTestProvider(PROVIDER,false,false,false,false,true,true,true,Criteria.POWER_LOW,Criteria.ACCURACY_FINE)}catch(_:IllegalArgumentException){};try{lm.setTestProviderEnabled(PROVIDER,true)}catch(_:Exception){}}
 @Suppress("DEPRECATION") private fun listen(){DatagramSocket(PORT).use{s->s.reuseAddress=true;s.broadcast=true;val buf=ByteArray(2048);while(running){try{val p=java.net.DatagramPacket(buf,buf.size);s.receive(p);val j=JSONObject(String(p.data,0,p.length));val loc=Location(PROVIDER).apply{latitude=j.getDouble("lat");longitude=j.getDouble("lon");if(!j.isNull("alt"))altitude=j.getDouble("alt");accuracy=if(j.isNull("accuracy"))10f else j.getDouble("accuracy").toFloat();if(!j.isNull("speed"))speed=j.getDouble("speed").toFloat();if(!j.isNull("bearing"))bearing=j.getDouble("bearing").toFloat();time=System.currentTimeMillis();elapsedRealtimeNanos=SystemClock.elapsedRealtimeNanos()};lm.setTestProviderLocation(PROVIDER,loc);getSystemService(NotificationManager::class.java).notify(20,note("${"%.6f".format(loc.latitude)}, ${"%.6f".format(loc.longitude)} • ±${loc.accuracy.toInt()} m"));sendBroadcast(Intent("org.ocfd.gpsreceiver.UPDATE").setPackage(packageName).putExtra("status","Connected to ${p.address.hostAddress}
${loc.latitude}, ${loc.longitude}
Accuracy ±${loc.accuracy.toInt()} m"))}catch(e:SecurityException){sendBroadcast(Intent("org.ocfd.gpsreceiver.UPDATE").setPackage(packageName).putExtra("status","Select GPS Receiver as the mock location app."));Thread.sleep(2000)}catch(_:Exception){}}}}
 override fun onDestroy(){running=false;io.shutdownNow();try{lm.removeTestProvider(PROVIDER)}catch(_:Exception){};super.onDestroy()}
 override fun onBind(i:Intent?)=null
 private fun note(t:String)=NotificationCompat.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.ic_menu_mylocation).setContentTitle("Receiving phone GPS").setContentText(t).setOngoing(true).setContentIntent(PendingIntent.getActivity(this,0,Intent(this,MainActivity::class.java),PendingIntent.FLAG_IMMUTABLE)).build()
 private fun createChannel(){if(Build.VERSION.SDK_INT>=26)getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(CHANNEL,"GPS receiver",NotificationManager.IMPORTANCE_LOW))}
}
