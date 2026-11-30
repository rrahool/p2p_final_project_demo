package com.premier.p2p.nav_drawer.current_share;


import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v7.app.AlertDialog;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageView;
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

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

import es.dmoral.toasty.Toasty;

/**
 * A simple {@link Fragment} subclass.
 */
public class Current_Share extends Fragment {


    public Current_Share() {
        // Required empty public constructor
    }



    ListView CustomList;
    String userCell;
    private ProgressDialog loading;
    ImageView imgNoData;

    String getStatus;

    int MAX_SIZE=999;
    public String ownerCell[]=new String[MAX_SIZE];
    public String ownerName[]=new String[MAX_SIZE];


    public static final String JSON_ARRAY = "result";



    public static final String KEY_SHARE_ID = "share_id";
    public static final String KEY_SUB_SHARE_ID = "sub_share_id";
    public static final String KEY_CELL = "cell";
    public static final String KEY_AMOUNT = "amount";
    public static final String KEY_SHARE_NUMBER= "share_number";
    public static final String KEY_SHARE_TYPE= "share_type";
    public static final String KEY_OWNER_NAME= "owner_name";
    public static final String KEY_BORROWER_NAME= "borrower_name";
    public static final String KEY_BORROWER_CELL = "borrower_cell";
    public static final String KEY_STATUS = "status";


    public static final String DATA_URL = "http://android.cseiiuc.cf/p2p/current_share.php?cell=";


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v= inflater.inflate(R.layout.fragment_current__share, container, false);


        CustomList=(ListView)v.findViewById(R.id.listViewCurrentShare);
        imgNoData=(ImageView)v.findViewById(R.id.imgNoDataCurrent_loan);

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

        String url = DATA_URL + userCell;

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


        Log.d("results",response);

        JSONObject jsonObject = null;
        ArrayList<HashMap<String, String>> list = new ArrayList<HashMap<String, String>>();
        try {
            jsonObject = new JSONObject(response);
            JSONArray result = jsonObject.getJSONArray(JSON_ARRAY);

            if (result.length()==0)
            {
                Toasty.error(getActivity(), "No Data Available!", Toast.LENGTH_SHORT).show();
                imgNoData.setImageResource(R.drawable.nodata);
            }
            else
            {

                for (int i = 0; i < result.length(); i++) {
                    JSONObject jo = result.getJSONObject(i);
                    String share_id = jo.getString(KEY_SHARE_ID);
                    String sub_share_id = jo.getString(KEY_SUB_SHARE_ID);
                    String amount = jo.getString(KEY_AMOUNT);
                    String share_number = jo.getString(KEY_SHARE_NUMBER);
                    String share_type = jo.getString(KEY_SHARE_TYPE);
                    String owner_name = jo.getString(KEY_OWNER_NAME);

                    String owner_cell = jo.getString(KEY_CELL);

                    //myDuration[]=new String[MAX_SIZE];
                   ownerName[i]=owner_name;
                   ownerCell[i]=owner_cell;


                    // Log.d("name amount p d",name+" "+amount+" "+percentage+" "+duration);


                    HashMap<String, String> user_msg = new HashMap<>();
                    user_msg.put(KEY_SHARE_ID, "Share ID: " + share_id);
                    user_msg.put(KEY_SUB_SHARE_ID, "Sub Share ID  " + sub_share_id);
                    user_msg.put(KEY_AMOUNT, "Share Price: Tk. " +amount);
                    user_msg.put(KEY_SHARE_NUMBER, "Share Number: " + share_number);
                    user_msg.put(KEY_SHARE_TYPE, "Share Type: " + share_type);
                    user_msg.put(KEY_OWNER_NAME, "Provider : " + owner_name);

                    list.add(user_msg);
                }
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }

        ListAdapter adapter = new SimpleAdapter(
                getActivity(), list, R.layout.current_share_list_items,
                new String[]{KEY_SHARE_ID,KEY_SUB_SHARE_ID, KEY_AMOUNT,KEY_SHARE_NUMBER,KEY_SHARE_TYPE,KEY_OWNER_NAME},
                new int[]{R.id.txtMyShareID, R.id.txtMySubShareID,R.id.txtMyAmount,R.id.txtMyShareNumber,R.id.txtMyShareType,R.id.txtMyOwnerName});
        CustomList.setAdapter(adapter);


        CustomList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long l) {



                AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());

                new AlertDialog.Builder(getActivity())
                        .setIcon(R.drawable.loading)
                        .setTitle("INFORMATION")
                        .setMessage("Owner Name: "+ownerName[position]+"\nOwner Cell: "+ownerCell[position])
                        .setCancelable(false)
                        .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {


                                // Perform Your Task Here--When Yes Is Pressed.

                                dialog.cancel();
                            }
                        }).show();




            }
        });


    }


    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        //you can set the title for your toolbar here for different fragments different titles
        getActivity().setTitle("Current Share");


    }



}
