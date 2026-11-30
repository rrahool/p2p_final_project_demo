package com.premier.p2p.company;

import android.app.NotificationManager;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.v4.app.NotificationCompat;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.premier.p2p.R;
import com.premier.p2p.db_config.LoginConfig;
import com.premier.p2p.db_config.ProfileConfig;
import com.premier.p2p.nav_drawer.share.AddShare;
import com.premier.p2p.nav_drawer.share.my_share.My_Share;
import com.premier.p2p.signin.SignInActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import es.dmoral.toasty.Toasty;

public class CompanyHome extends AppCompatActivity {

    //for double back press to exit
    private static final int TIME_DELAY = 2000;
    private static long back_pressed;


    public String status;


    private ProgressDialog loading;

    public static final String DATA_URL = "http://android.cseiiuc.cf/p2p/company_notification.php";

    public static final String DATA_URL_SHARE = "http://android.cseiiuc.cf/p2p/share_notification.php";

    public static final String KEY_STATUS ="status";
    String userCell;

    ImageView btnCompanyCurrentShare,btnMyShare, btnPublishShare,btnLogOut;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_company_home);


        //For action bar
        ActionBar actionBar = getSupportActionBar();
        actionBar.setLogo(R.mipmap.ic_launcher);
        actionBar.setDisplayUseLogoEnabled(true);
        actionBar.setHomeButtonEnabled(true);
        actionBar.setDisplayShowHomeEnabled(true);
        actionBar.setTitle("Company Panel");


        SharedPreferences sharedPreferences;

        //Fetching cell from shared preferences
        sharedPreferences =getSharedPreferences(LoginConfig.SHARED_PREF_NAME, Context.MODE_PRIVATE);
        String cell = sharedPreferences.getString(LoginConfig.CELL_SHARED_PREF, "Not Available");
        userCell = cell;

        getNotification();//call notification method



        btnCompanyCurrentShare=(ImageView)findViewById(R.id.btnCompanyCurrentShare);
        btnMyShare=(ImageView)findViewById(R.id.btnViewMySahre);
        btnPublishShare =(ImageView)findViewById(R.id.btnPublishShare);
        btnLogOut=(ImageView)findViewById(R.id.btnLogout);


        btnLogOut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(CompanyHome.this, SignInActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            }
        });


        btnPublishShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {




                if(status.equals("0")) {

                    AlertDialog.Builder builder = new AlertDialog.Builder(CompanyHome.this);

                    new AlertDialog.Builder(CompanyHome.this)
                            .setIcon(R.drawable.loading)
                            .setMessage("Your Account is Pending! Wait for Admin approval!")
                            .setCancelable(false)
                            .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int which) {

                                    // Perform Your Task Here--When Yes Is Pressed.
                                    dialog.cancel();
                                }
                            }).show();

                }

                else {

                    Intent intent = new Intent(CompanyHome.this, AddShare.class);
                    intent.putExtra("share_type", "company");
                    intent.putExtra("status", status);
                    startActivity(intent);

                }
            }
        });



        btnCompanyCurrentShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {



                if(status.equals("0")) {

                    AlertDialog.Builder builder = new AlertDialog.Builder(CompanyHome.this);

                    new AlertDialog.Builder(CompanyHome.this)
                            .setIcon(R.drawable.loading)
                            .setMessage("Your Account is Pending! Wait for Admin approval")
                            .setCancelable(false)
                            .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int which) {

                                    // Perform Your Task Here--When Yes Is Pressed.
                                    dialog.cancel();
                                }
                            }).show();

                }

                else {

                    Intent intent = new Intent(CompanyHome.this, CompanyCurrentShare.class);
                    startActivity(intent);

                }
            }
        });


        btnMyShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {




                if(status.equals("0")) {

                    AlertDialog.Builder builder = new AlertDialog.Builder(CompanyHome.this);

                    new AlertDialog.Builder(CompanyHome.this)
                            .setIcon(R.drawable.loading)
                            .setMessage("Your Account is Pending! Wait for Admin approval")
                            .setCancelable(false)
                            .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int which) {

                                    // Perform Your Task Here--When Yes Is Pressed.
                                    dialog.cancel();
                                }
                            }).show();

                }

                else {
                    Intent intent = new Intent(CompanyHome.this, My_Share.class);
                    intent.putExtra("share_type", "company");
                    intent.putExtra("account_type", "not_admin");
                    startActivity(intent);

                }
            }
        });

    }




    private void getNotification() {

        //loading = ProgressDialog.show(this,"Please wait...","Fetching...",false,false);



        String url = DATA_URL +"?cell="+ userCell;  // url for connecting php file

        StringRequest stringRequest = new StringRequest(url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                        showJSON(response);
            }
        },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                        Log.d("Volley Error","Error:"+error);
                        //  Toast.makeText(getActivity(), "No Internet Connection!", Toast.LENGTH_LONG).show();
                        Toasty.error(CompanyHome.this, "No Internet Connection!", Toast.LENGTH_LONG).show();

                    }
                });

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
    }



    private void showJSON(String response) {

        try {
            JSONObject jsonObject = new JSONObject(response);
            JSONArray result = jsonObject.getJSONArray(ProfileConfig.JSON_ARRAY);
            JSONObject NotificationData = result.getJSONObject(0);


            status =NotificationData.getString(KEY_STATUS);

            int i=0;

            if(i==0) {
                if (status.equals("0")) {
                    ShowNotification("Account Pending");
                } else if (status.equals("1")) {
                    ShowNotification("Account Active");
                }

                i++;
            }










        } catch (JSONException e) {
            e.printStackTrace();
        }


    }






    public void ShowNotification(String msg)
    {

        NotificationCompat.Builder mNotifyBuilder;
        NotificationManager mNotificationManager;
        int notifyID = 9001;
        mNotificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        mNotifyBuilder = new NotificationCompat.Builder(CompanyHome.this)
                .setContentTitle("Notification")
                .setContentText(msg)
                .setSmallIcon(R.mipmap.ic_launcher);
        mNotifyBuilder.setAutoCancel(true);
        mNotificationManager.notify(notifyID, mNotifyBuilder.build());
    }




    //double backpress to exit
    @Override
    public void onBackPressed() {
        if (back_pressed + TIME_DELAY > System.currentTimeMillis()) {
            super.onBackPressed();
        } else {
            Toast.makeText(this, "Press once again to exit!",
                    Toast.LENGTH_SHORT).show();
        }
        back_pressed = System.currentTimeMillis();
    }
}
