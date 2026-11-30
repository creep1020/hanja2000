package kr.hanja.study;
import android.app.*;
import android.content.*;
import android.os.Build;
import java.util.Calendar;
import java.text.SimpleDateFormat;
import java.util.Locale;
public class Reminder extends BroadcastReceiver {
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("reminder202",Context.MODE_PRIVATE);}
 static PendingIntent alarm(Context c){return PendingIntent.getBroadcast(c,202,new Intent(c,Reminder.class).setAction("kr.hanja.study.REMIND"),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
 static void schedule(Context c){AlarmManager a=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);PendingIntent pi=alarm(c);a.cancel(pi);if(!prefs(c).getBoolean("enabled",true))return;Calendar t=Calendar.getInstance();t.set(Calendar.HOUR_OF_DAY,prefs(c).getInt("hour",7));t.set(Calendar.MINUTE,prefs(c).getInt("minute",0));t.set(Calendar.SECOND,0);t.set(Calendar.MILLISECOND,0);if(t.getTimeInMillis()<=System.currentTimeMillis())t.add(Calendar.DATE,1);if(Build.VERSION.SDK_INT<31||a.canScheduleExactAlarms())a.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,t.getTimeInMillis(),pi);else a.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,t.getTimeInMillis(),pi);}
 @Override public void onReceive(Context c,Intent i){if(!"kr.hanja.study.REMIND".equals(i.getAction())){schedule(c);return;}schedule(c);if(!prefs(c).getBoolean("enabled",true))return;String today=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new java.util.Date());if(today.equals(prefs(c).getString("completed","")))return;if(Build.VERSION.SDK_INT>=33&&c.checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=android.content.pm.PackageManager.PERMISSION_GRANTED)return;NotificationManager n=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);if(Build.VERSION.SDK_INT>=26)n.createNotificationChannel(new NotificationChannel("study202","한자 학습 알림",NotificationManager.IMPORTANCE_DEFAULT));PendingIntent open=PendingIntent.getActivity(c,203,new Intent(c,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,"study202"):new Notification.Builder(c);n.notify(202,b.setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("오늘도 한자 공부할 시간이에요!").setContentText("하루 10분, 한자 2급을 향한 한 걸음.").setContentIntent(open).setAutoCancel(true).build());}
}
