package com.premier.p2p;

import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.premier.p2p.sample_bc.MyService;
import com.premier.p2p.signin.SignInActivity;
import com.premier.p2p.signup.CompanySignUp;
import com.premier.p2p.signup.SignUpActivity;
import com.premier.p2p.utility.InternetConnectionCheck;

import java.util.Calendar;

import customfonts.MyTextView;
import es.dmoral.toasty.Toasty;


public class MainActivity extends AppCompatActivity {

    MyTextView signin, signup;
    LinearLayout get;

    private PendingIntent pendingIntent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //Internet connection check
        if (!InternetConnectionCheck.isConnected(MainActivity.this)) {
            InternetConnectionCheck.buildDialog(MainActivity.this).show();
        } else {

            Toasty.success(MainActivity.this, "Welcome", Toast.LENGTH_SHORT).show();
            setContentView(R.layout.activity_main);
        //link to xml file

        signin = (MyTextView) findViewById(R.id.btnBankNext);
        signup = (MyTextView) findViewById(R.id.signup);


//for background service

            Intent in=new Intent(MainActivity.this,MyService.class);
            //  startService(in);
            pendingIntent = PendingIntent.getService(MainActivity.this, 0, in, 0);

            AlarmManager alarmManager = (AlarmManager)getSystemService(ALARM_SERVICE);

                Calendar calendar = Calendar.getInstance();

                calendar.setTimeInMillis(System.currentTimeMillis());

                calendar.add(Calendar.SECOND, 10);

            // alarmManager.set(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);

            alarmManager.setRepeating(AlarmManager.RTC_WAKEUP, Calendar.getInstance().getTimeInMillis(), 6 * 1000, pendingIntent);


          //  Toast.makeText(MainActivity.this, "Start Service Alarm", Toast.LENGTH_LONG).show();


//background service stop


            signup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {



                final String[] cityList = {"Individual", "Company"};

                AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this, R.style.MyDialogTheme);
                builder.setTitle("Select Account Type");
                builder.setIcon(R.drawable.gender);


                builder.setCancelable(false);
                builder.setItems(cityList, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int position) {
                        switch (position) {
                            case 0:

                                Intent it = new Intent(MainActivity.this, SignUpActivity.class);
                                startActivity(it);
                                break;

                            case 1:

                                Intent intent = new Intent(MainActivity.this, CompanySignUp.class);
                                startActivity(intent);
                                break;
                        }
                    }
                });
                builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {

                    @Override
                    public void onClick(DialogInterface dialog, int position) {
                        dialog.dismiss();
                    }
                });

                AlertDialog genderTypeDialog = builder.create();

                genderTypeDialog.show();


            }
        });

        signin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {



                //*************end***************//
                Intent it = new Intent(MainActivity.this, SignInActivity.class);
                startActivity(it);
            }
        });
    }
 }


    @Override
    protected void onDestroy() {

         super.onDestroy();
    }
}
