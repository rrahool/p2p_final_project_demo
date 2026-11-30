package com.premier.p2p.sample_bc;

import android.app.NotificationManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.support.v4.app.NotificationCompat;
import android.util.Log;
import android.widget.Toast;

import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.premier.p2p.R;
import com.premier.p2p.db_config.ProfileConfig;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import es.dmoral.toasty.Toasty;

import static android.content.Context.MODE_PRIVATE;

/**
 * Created by Noor Mohammed on 03-Jan-2018.
 */

public class Share_Notification {

    //Declare SharedPreferences
    SharedPreferences pref;
    SharedPreferences.Editor editor;

    public static final String PREFS_GAME ="com.premier.p2p.shareid";

    public Context context;
    public static final String DATA_URL_SHARE = "http://android.cseiiuc.cf/p2p/share_notification.php";

    public void getShareNotification(Context c) {


        //Creating SharedPreferences name game and mode is private
        pref = c.getSharedPreferences(PREFS_GAME, MODE_PRIVATE);
        editor = pref.edit();

        //set initial score
        final String share_id = pref.getString("share_id", "");
        context = c;
        Log.d("Share ID ",""+share_id);





            //no to do anything


            String url = DATA_URL_SHARE; // url for connecting php file

            StringRequest stringRequest = new StringRequest(url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {

                    showShareJSON(response);
                }
            },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {

                            Log.d("Volley Error", "Error:" + error);
                            //  Toast.makeText(getActivity(), "No Internet Connection!", Toast.LENGTH_LONG).show();
                            Toasty.error(context, "No Internet Connection!", Toast.LENGTH_LONG).show();

                        }
                    });

            RequestQueue requestQueue = Volley.newRequestQueue(context);
            requestQueue.add(stringRequest);
        }




    private void showShareJSON(String response) {






        try {
            JSONObject jsonObject = new JSONObject(response);
            JSONArray result = jsonObject.getJSONArray(ProfileConfig.JSON_ARRAY);


            Log.d("result",""+result);


            String share_no[]=new String[result.length()];
            for(int i=0;i<result.length();i++) {
                JSONObject NotificationData = result.getJSONObject(i);

                share_no[i] = NotificationData.getString("share_id");


            }


            String getSaveID = pref.getString("share_id", "");

            Log.d("id",getSaveID);

            if (!getSaveID.equals(String.valueOf(share_no[result.length()- 1]))) {


                Log.d("share id", share_no[result.length() - 1]);
                ShowShareNotification(" Share ID " + share_no[result.length() - 1] + " Active");

                editor.putString("share_id", ""+share_no[result.length()-1]);
                editor.commit();


            }

        } catch (JSONException e) {
            e.printStackTrace();
        }


    }


    public void ShowShareNotification(String msg)
    {

        NotificationCompat.Builder mNotifyBuilder;
        NotificationManager mNotificationManager;
        int notifyID = 9002;
        mNotificationManager = (NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE);
        mNotifyBuilder = new NotificationCompat.Builder(context)
                .setContentTitle("Share Notification")
                .setContentText(msg)
                .setSmallIcon(R.mipmap.ic_launcher);
        mNotifyBuilder.setAutoCancel(true);
        mNotificationManager.notify(notifyID, mNotifyBuilder.build());
    }







}
