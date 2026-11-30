package com.premier.p2p.nav_drawer.profile;


import android.app.NotificationManager;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.app.NotificationCompat;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.premier.p2p.R;
import com.premier.p2p.db_config.LoginConfig;
import com.premier.p2p.db_config.ProfileConfig;
import com.premier.p2p.utility.Constants;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import customfonts.MyTextView;
import es.dmoral.toasty.Toasty;

import static android.content.Context.MODE_PRIVATE;

/**
 * A simple {@link Fragment} subclass.
 */
public class ProfileFragment extends Fragment {


    //Declare shared Preference
    SharedPreferences pref;
    SharedPreferences.Editor editor;
    //declare shared prefernce file name




    MyTextView txtName,txtName2,txtWarning,txtGender,txtCell,txtEmail;

    String UserCell;

    private ProgressDialog loading;

    SharedPreferences sharedPreferences;



    public ProfileFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v= inflater.inflate(R.layout.fragment_profile, container, false);


        //Fetching cell from shared preferences
        sharedPreferences =getContext().getSharedPreferences(LoginConfig.SHARED_PREF_NAME, MODE_PRIVATE);
        String cell = sharedPreferences.getString(LoginConfig.CELL_SHARED_PREF, "Not Available");
        UserCell = cell;

        txtName=(MyTextView)v.findViewById(R.id.txtLoanId);
        txtName2=(MyTextView)v.findViewById(R.id.txtName2);
        txtCell=(MyTextView)v.findViewById(R.id.txtCell);
        txtEmail=(MyTextView)v.findViewById(R.id.txtEmail);
        txtGender=(MyTextView)v.findViewById(R.id.txtGender);

        txtWarning=(MyTextView)v.findViewById(R.id.txtWarning);

        //For hide any view i.e Button,textview
      // txtWarning.setVisibility(View.INVISIBLE);
       // txtWarning.setVisibility(View.VISIBLE);


        //Creating SharedPreferences name game and mode is private
        pref=getActivity().getSharedPreferences(Constants.PREFS_MEMBER_ACTIVE,MODE_PRIVATE);
        editor=pref.edit();

        //call function
        getData();

        return v;
    }


    private void getData() {

        //loading = ProgressDialog.show(this,"Please wait...","Fetching...",false,false);

        //showing progress dialog
        loading = new ProgressDialog(getActivity());
        loading.setIcon(R.drawable.wait_icon);
        loading.setTitle("Loading");
        loading.setMessage("Please wait....");
        loading.show();


        String url = ProfileConfig.DATA_URL + UserCell;  // url for connecting php file

        StringRequest stringRequest = new StringRequest(url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                loading.dismiss();
                showJSON(response);
            }
        },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                        Log.d("Volley Error","Error:"+error);
                      //  Toast.makeText(getActivity(), "No Internet Connection!", Toast.LENGTH_LONG).show();
                        Toasty.error(getActivity(), "No Internet Connection!", Toast.LENGTH_LONG).show();
                        loading.dismiss();
                    }
                });

        RequestQueue requestQueue = Volley.newRequestQueue(getActivity());
        requestQueue.add(stringRequest);
    }



    private void showJSON(String response) {


        String fname = "";
        String lname = "";
        String email = "";
        String cell = "";
        String gender = "";
        //String fullName="";
        int mode=0;


        try {
            JSONObject jsonObject = new JSONObject(response);
            JSONArray result = jsonObject.getJSONArray(ProfileConfig.JSON_ARRAY);
            JSONObject ProfileData = result.getJSONObject(0);

            fname = ProfileData.getString(ProfileConfig.KEY_FNAME);
            lname = ProfileData.getString(ProfileConfig.KEY_LNAME);
            cell = ProfileData.getString(ProfileConfig.KEY_CELL);
            email = ProfileData.getString(ProfileConfig.KEY_EMAIL);
            gender = ProfileData.getString(ProfileConfig.KEY_GENDER);
            mode = ProfileData.getInt(ProfileConfig.KEY_MODE);




                editor.putInt(Constants.MODE,mode);
                editor.commit();


            //Concatenate first name & last name string
           // fullName=fname + " "+lname;





        } catch (JSONException e) {
            e.printStackTrace();
        }

        //textViewResult.setText("Name:\t"+name+"\nAddress:\t" +address+ "\nVice Chancellor:\t"+ vc);

        txtName.setText(fname+" "+lname);
        txtName2.setText(fname+" "+lname);
        txtGender.setText(gender);
        txtCell.setText(cell);
        txtEmail.setText(email);

        Log.d("names",fname);
        //Log.d("names2",fullName);

        int getSaveMode=pref.getInt("mode",0);



        if(getSaveMode==Constants.AccountDisable)
        {
            txtWarning.setVisibility(View.VISIBLE);
            txtWarning.setText("Temporary Account. Please Confirm Full Registration!");
            txtWarning.setTextColor(Color.RED);
            ShowNotification("Please Confirm Full Registration");

        }


        else if(getSaveMode==Constants.AccountActive)
        {
            txtWarning.setVisibility(View.VISIBLE);
            txtWarning.setText("Account Status: ACTIVE");
            txtWarning.setTextColor(Color.GREEN);
            ShowNotification("Account Active");

        }

        else if(getSaveMode==Constants.AccountRejected)
        {
            txtWarning.setVisibility(View.VISIBLE);
            txtWarning.setText("Account Status: REJECTED");
            txtWarning.setTextColor(Color.RED);
            ShowNotification("Account Rejected");

        }

        else if(getSaveMode==Constants.AccountPending)
        {
            txtWarning.setVisibility(View.VISIBLE);
            txtWarning.setText("Account Status: Pending\nWait For Admin Approval!");
            txtWarning.setTextColor(Color.BLUE);
            ShowNotification("Account Pending");

        }

        else
        {
            txtWarning.setVisibility(View.VISIBLE);
            txtWarning.setText("This is temporary registration.Please confirm full registration.");

        }


    }


    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        //you can set the title for your toolbar here for different fragments different titles
        getActivity().setTitle("Profile");


    }

    public void ShowNotification(String msg)
    {

        NotificationCompat.Builder mNotifyBuilder;
        NotificationManager mNotificationManager;
        int notifyID = 9001;
        mNotificationManager = (NotificationManager)getActivity(). getSystemService(Context.NOTIFICATION_SERVICE);
        mNotifyBuilder = new NotificationCompat.Builder(getActivity())
                .setContentTitle("Notification")
                .setContentText(msg)
                .setSmallIcon(R.mipmap.ic_launcher);
        mNotifyBuilder.setAutoCancel(true);
        mNotificationManager.notify(notifyID, mNotifyBuilder.build());
    }

}

