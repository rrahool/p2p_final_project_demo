package com.premier.p2p.sample_bc;

/**
 * Created by Noor Mohammed on 7/31/2016.
 */

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.support.annotation.Nullable;

public class MyService extends Service {


    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
    @Override
    public void onCreate() {
       // Toast.makeText(getApplicationContext(), "Service created", Toast.LENGTH_LONG).show();

    }

//
//    @Override
//    public int onStartCommand(Intent intent, int flags, int startId) {
//        //return super.onStartCommand(intent, flags, startId);
//
//        Toast.makeText(getApplicationContext(), "Service started", Toast.LENGTH_LONG).show();
//        return START_NOT_STICKY;
//    }


    @Override
    public void onStart(Intent intent, int startId) {
        super.onStart(intent, startId);



         Share_Notification sn=new Share_Notification();
         sn.getShareNotification(getApplicationContext());

     //   Toast.makeText(this, "MyAlarmService.onStart()", Toast.LENGTH_LONG).show();

    }


    @Override

    public boolean onUnbind(Intent intent) {

        //Toast.makeText(this, "MyAlarmService.onUnbind()", Toast.LENGTH_LONG).show();

        return super.onUnbind(intent);

    }

    @Override
    public void onDestroy() {
       // Toast.makeText(getApplicationContext(), "Service destroyed", Toast.LENGTH_SHORT).show();
    }
}
