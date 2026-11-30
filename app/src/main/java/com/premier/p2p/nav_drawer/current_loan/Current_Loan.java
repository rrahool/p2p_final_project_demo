package com.premier.p2p.nav_drawer.current_loan;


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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import es.dmoral.toasty.Toasty;

/**
 * A simple {@link Fragment} subclass.
 */
public class Current_Loan extends Fragment {


    public Date firstDate;
    public Date secondDate ;
    String msg;

    ListView CustomList;
    String userCell;
    private ProgressDialog loading;
    ImageView imgNoData;

    String getStatus;


    int MAX_SIZE=999;
    public String borrowerCell[]=new String[MAX_SIZE];
    public String borrowerName[]=new String[MAX_SIZE];
    public String Status[]=new String[MAX_SIZE];

    public String activeDate[]=new String[MAX_SIZE];
    public String endingDate[]=new String[MAX_SIZE];

    public static final String KEY_NAME = "name";
    public static final String KEY_CELL = "cell";
    public static final String KEY_BORROWER_NAME = "borrower_name";
    public static final String KEY_AMOUNT = "amount";
    public static final String KEY_PERCENTAGE = "percentage";
    public static final String KEY_DURATION = "duration";
  //  public static final String KEY_CELL = "cell";
    public static final String KEY_OWNER_CELL = "owner_cell";
    public static final String KEY_STATUS= "status";
    public static final String KEY_LOAN_ID= "loan_id";
    public static final String JSON_ARRAY = "result";

    public static final String DATA_URL = "http://android.cseiiuc.cf/p2p/current_loan.php?cell=";




    public Current_Loan() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v= inflater.inflate(R.layout.fragment_current__loan, container, false);

        CustomList=(ListView)v.findViewById(R.id.listViewCurrentLoan);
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
                    String name = jo.getString(KEY_NAME);
                    String amount = jo.getString(KEY_AMOUNT);
                    String percentage = jo.getString(KEY_PERCENTAGE);
                    String duration = jo.getString(KEY_DURATION);
                    String status = jo.getString(KEY_STATUS);
                    String loan_id = jo.getString(KEY_LOAN_ID);
                    String borrower_name = jo.getString(KEY_BORROWER_NAME);
                    String borrower_cell = jo.getString(KEY_CELL);

                    String active_date = jo.getString("active_date");
                    String ending_date = jo.getString("ending_date");

                    activeDate[i]=active_date;
                    endingDate[i]=ending_date;

                    borrowerName[i]=borrower_name;
                    borrowerCell[i]=borrower_cell;
                    Status[i]=status;

                    if(status.equals("0"))
                    {
                       getStatus="PENDING";
                    }

                   else if(status.equals("1"))
                    {
                         getStatus="ACCEPTED";
                    }
                    if(status.equals("2"))
                    {
                         getStatus="REJECTED";
                    }


                    Log.d("name amount p d",name+" "+amount+" "+percentage+" "+duration);


                    HashMap<String, String> user_msg = new HashMap<>();
                    user_msg.put(KEY_NAME, "Lender: " + name);
                    user_msg.put(KEY_AMOUNT, "Loan Amount Tk. " + amount);
                    user_msg.put(KEY_PERCENTAGE, "Percentage: " + percentage + "%");
                    user_msg.put(KEY_DURATION, "Duration: " + duration + " Months");
                    user_msg.put(KEY_STATUS, "Status: " + getStatus);
                    user_msg.put(KEY_LOAN_ID, "Loan ID: " + loan_id);
                    user_msg.put(KEY_BORROWER_NAME, "Borrower: " + borrower_name);

                    list.add(user_msg);
                }
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }

        ListAdapter adapter = new SimpleAdapter(
                getActivity(), list, R.layout.current_loan_list_item,
                new String[]{KEY_NAME,KEY_AMOUNT, KEY_PERCENTAGE,KEY_DURATION,KEY_STATUS,KEY_LOAN_ID,KEY_BORROWER_NAME},
                new int[]{R.id.txtLenderName, R.id.txtAmount,R.id.txtPercentage,R.id.txtDuration,R.id.txtStatus,R.id.txtLoan_id,R.id.txtBorrowerName});
        CustomList.setAdapter(adapter);



        CustomList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long l) {


                String s=activeDate[position];
                String e=endingDate[position];

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);
              try {

                  firstDate = sdf.parse(s);
                  secondDate = sdf.parse(e);

              }
              catch (Exception exception)
              {
                  Log.d("Exception",""+exception);
              }

                long diffInMillies = (secondDate.getTime() - firstDate.getTime());
                long diff = TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS);






                if (Status [position].equals("0"))
                {


                    //SpannableStringBuilder builder = new SpannableStringBuilder();
                    msg="Loan Pending. Wait for activation";
                    //String red = "this is red";


                }
                else if (diff<0)
                {
                  msg="Time Expired";
                }
                else
                {
                    msg=diff+" Days Remaining";
                }




                AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());

                new AlertDialog.Builder(getActivity())
                        .setIcon(R.drawable.loading)
                        .setTitle("INFORMATION")
                        .setMessage("Borrower Name: "+borrowerName[position]+"\nBorrower Cell: "+borrowerCell[position]+"\nDuration: "+msg)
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
        getActivity().setTitle("Current Loan");


    }

}
