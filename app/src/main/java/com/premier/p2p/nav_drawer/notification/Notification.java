package com.premier.p2p.nav_drawer.notification;


import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Toast;

import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.premier.p2p.R;
import com.premier.p2p.db_config.LoginConfig;
import com.premier.p2p.db_config.NotificationConfig;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

import es.dmoral.toasty.Toasty;

/**
 * A simple {@link Fragment} subclass.
 */
public class Notification extends Fragment {


    ListView CustomList;
    String userCell;
    private ProgressDialog loading;

    int MAX_SIZE=999;

    public String myLoanId[]=new String[MAX_SIZE];
    public String myCell[]=new String[MAX_SIZE];
    public String myAmount[]=new String[MAX_SIZE];
    public String myPercentage[]=new String[MAX_SIZE];
    public String myDuration[]=new String[MAX_SIZE];
    public String borrowerName[]=new String[MAX_SIZE];

    public Notification() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v= inflater.inflate(R.layout.fragment_notification, container, false);
        CustomList=(ListView)v.findViewById(R.id.listViewNotification);

        SharedPreferences sharedPreferences;

        //Fetching cell from shared preferences
        sharedPreferences =getContext().getSharedPreferences(LoginConfig.SHARED_PREF_NAME, Context.MODE_PRIVATE);
        String cell = sharedPreferences.getString(LoginConfig.CELL_SHARED_PREF, "Not Available");
        userCell = cell;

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

        String url = NotificationConfig.DATA_URL+userCell ;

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

                        loading.dismiss();
                        Toasty.error(getActivity(), "Network Error!", Toast.LENGTH_LONG).show();
                    }
                });

        RequestQueue requestQueue = Volley.newRequestQueue(getActivity());
        requestQueue.add(stringRequest);
    }


    private void showJSON(String response) {



        JSONObject jsonObject = null;
        ArrayList<HashMap<String, String>> list = new ArrayList<HashMap<String, String>>();
        try {
            jsonObject = new JSONObject(response);

            JSONArray result = jsonObject.getJSONArray(NotificationConfig.JSON_ARRAY);
            if (result.length() == 0) {
                Toasty.error(getActivity(), "No Notification Available!", Toast.LENGTH_SHORT).show();
            }




                for (int i = 0; i < result.length(); i++) {
                    JSONObject jo = result.getJSONObject(i);
                    String amount = jo.getString(NotificationConfig.KEY_AMOUNT);
                    String percentage = jo.getString(NotificationConfig.KEY_PERCENTAGE);
                    String duration = jo.getString(NotificationConfig.KEY_DURATION);
                    String cell = jo.getString(NotificationConfig.KEY_CELL);
                    String borrower_name = jo.getString(NotificationConfig.KEY_BORROWER_NAME);
                    String loan_id = jo.getString(NotificationConfig.KEY_LOAN_ID);
                    //String myCell[]=new String[result.length()];
                    //String myCell[]=new String[result.length()];



                    myCell[i] = jo.getString(NotificationConfig.KEY_CELL);
                    myAmount[i] = jo.getString(NotificationConfig.KEY_AMOUNT);
                    myPercentage[i] = jo.getString(NotificationConfig.KEY_PERCENTAGE);
                    myDuration[i] = jo.getString(NotificationConfig.KEY_DURATION);
                    borrowerName[i] = jo.getString(NotificationConfig.KEY_BORROWER_NAME);
                    myLoanId[i] = jo.getString(NotificationConfig.KEY_LOAN_ID);


                    HashMap<String, String> user_msg = new HashMap<>();
                    user_msg.put(NotificationConfig.KEY_AMOUNT, "Loan Amount Tk. " + amount);
                    user_msg.put(NotificationConfig.KEY_PERCENTAGE, "Percentage: " + percentage + "%");
                    user_msg.put(NotificationConfig.KEY_DURATION, "Duration: " + duration + " Months");
                    user_msg.put(NotificationConfig.KEY_CELL, cell);
                    user_msg.put(NotificationConfig.KEY_LOAN_ID, loan_id);
                    user_msg.put(NotificationConfig.KEY_BORROWER_NAME, borrower_name + " applied for a loan");

                    list.add(user_msg);
                }

            } catch(JSONException e){
                e.printStackTrace();
            }

            ListAdapter adapter = new SimpleAdapter(
                    getActivity(), list, R.layout.notification_list_items,
                    new String[]{NotificationConfig.KEY_BORROWER_NAME, NotificationConfig.KEY_AMOUNT},
                    new int[]{R.id.txtLoanId, R.id.txtAmount});
            CustomList.setAdapter(adapter);


            CustomList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> adapterView, View view, int position, long l) {


                    Intent intent = new Intent(getActivity(), NotificationDetails.class);
                    intent.putExtra("amount", myAmount[position]);
                    intent.putExtra("percentage", myPercentage[position]);
                    intent.putExtra("duration", myDuration[position]);
                    intent.putExtra("cell", myCell[position]);
                    intent.putExtra("borrower_name", borrowerName[position]);
                    intent.putExtra("loan_id", myLoanId[position]);

                    Log.d("CELL", myCell[position]);
                    Log.d("AMOUNT", myAmount[position]);
                    Log.d("PERCENTAGE", myPercentage[position]);
                    Log.d("DURATION", myDuration[position]);


                    startActivity(intent);


                }
            });



    }



    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        //you can set the title for your toolbar here for different fragments different titles
        getActivity().setTitle("Notifications");


    }

}
