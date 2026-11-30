package com.premier.p2p.admin.current_loan;

import android.app.ProgressDialog;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.premier.p2p.R;
import com.premier.p2p.db_config.MyLoanConfig;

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

public class Current_Loan extends AppCompatActivity {

    private ProgressDialog loading;
    ImageView imgNoData;
    ListView CustomList;
    TextView txtOwnerName,txtBorrowerName,txtOwnerCell,txtBorrowerCell,txtAmount,txtPercentage,txtDuration;


    public Date firstDate;
    public Date secondDate ;
    String msg;


    int MAX_SIZE=999;
    public String activeDate[]=new String[MAX_SIZE];
    public String endingDate[]=new String[MAX_SIZE];

    public static final String KEY_OWNER_NAME = "owner_name";
    public static final String KEY_BORROWER_NAME = "borrower_name";

    public static final String KEY_OWNER_CELL = "owner_cell";
    public static final String KEY_BORROWER_CELL = "borrower_cell";

    public static final String KEY_AMOUNT = "amount";
    public static final String KEY_PERCENTAGE = "percentage";
    public static final String KEY_DURATION = "duration";
    public static final String KEY_CELL = "cell";
    public static final String KEY_LOAN_ID = "loan_id";
    public static final String KEY_REMAIN_DAYS = "remain_days";
    public static final String KEY_END_DATE = "ending_date";

    public static final String DATA_URL= "http://android.cseiiuc.cf/p2p/active_loan.php";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_current__loan);
        txtOwnerName=(TextView)findViewById(R.id.txtOwnerName);
        txtBorrowerName=(TextView)findViewById(R.id.txtBorrowerName);
        txtOwnerCell=(TextView)findViewById(R.id.txtShareOwnerCell);
        txtBorrowerCell=(TextView)findViewById(R.id.txtShareBorrowerCell);
        txtAmount=(TextView)findViewById(R.id.txtAmount);
        txtPercentage=(TextView)findViewById(R.id.txtPercentage);
        txtDuration=(TextView)findViewById(R.id.txtDuration);

        getSupportActionBar().setHomeButtonEnabled(true); //for back button
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);//for back button
        getSupportActionBar().setTitle("Current Active Loan");


        CustomList=(ListView)findViewById(R.id.current_loan_list);
     //call to function
        getData();



    }



    private void getData() {

        //showing progress dialog
        loading = new ProgressDialog(Current_Loan.this);
        loading.setIcon(R.drawable.wait_icon);
        loading.setTitle("Loading");
        loading.setMessage("Please wait....");
        loading.show();

        String url = DATA_URL;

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
                        Toasty.error(Current_Loan.this, "Network Error!", Toast.LENGTH_LONG).show();
                    }
                });

        RequestQueue requestQueue = Volley.newRequestQueue(Current_Loan.this);
        requestQueue.add(stringRequest);
    }



    private void showJSON(String response) {


        JSONObject jsonObject = null;
       final ArrayList<HashMap<String, String>> list = new ArrayList<HashMap<String, String>>();
        try {
            jsonObject = new JSONObject(response);
            JSONArray result = jsonObject.getJSONArray(MyLoanConfig.JSON_ARRAY);

            if (result.length() == 0) {
                Toasty.error(Current_Loan.this, "No Data Available!", Toast.LENGTH_SHORT).show();
                // imgNoData.setImageResource(R.drawable.nodata);
            } else {

                for (int i = 0; i < result.length(); i++) {
                    JSONObject jo = result.getJSONObject(i);

                    String owner_name = jo.getString(KEY_OWNER_NAME);
                    String borrower_name = jo.getString(KEY_BORROWER_NAME);
                    String owner_cell = jo.getString(KEY_OWNER_CELL);
                    String borrower_cell = jo.getString(KEY_BORROWER_CELL);

                    String amount = jo.getString(KEY_AMOUNT);
                    String percentage = jo.getString(KEY_PERCENTAGE);
                    String duration = jo.getString(KEY_DURATION);
                    String loanId = jo.getString(KEY_LOAN_ID);

                    String active_date = jo.getString("active_date");
                    String ending_date = jo.getString("ending_date");

                    String remaingDays = RemainingDays(active_date, ending_date);
                    //activeDate[i]=active_date;
                    //endingDate[i]=ending_date;

                    //borrowerName[i]=borrower_name;
                    //borrowerCell[i]=borrower_cell;


                    HashMap<String, String> user_msg = new HashMap<>();

                    user_msg.put(KEY_OWNER_NAME, owner_name);
                    user_msg.put(KEY_BORROWER_NAME, borrower_name);
                    user_msg.put(KEY_OWNER_CELL, owner_cell);
                    user_msg.put(KEY_BORROWER_CELL, borrower_cell);

                    user_msg.put(KEY_AMOUNT, "Tk. " + amount);
                    user_msg.put(KEY_PERCENTAGE, percentage + " %");
                    user_msg.put(KEY_DURATION, duration + " Month");
                    user_msg.put(KEY_LOAN_ID, "Loan ID: " + loanId);
                    user_msg.put(KEY_REMAIN_DAYS, ": " + remaingDays);
                    user_msg.put(KEY_END_DATE, ": " + ending_date);

                    list.add(user_msg);
                }
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }

        ListAdapter adapter = new SimpleAdapter(
                Current_Loan.this, list, R.layout.loan_list_items,
                new String[]{KEY_LOAN_ID, KEY_OWNER_NAME, KEY_BORROWER_NAME, KEY_OWNER_CELL, KEY_BORROWER_CELL, KEY_AMOUNT, KEY_PERCENTAGE, KEY_DURATION, KEY_REMAIN_DAYS,KEY_END_DATE},
                new int[]{R.id.txtCurrentLoanId, R.id.txtOwnerName, R.id.txtBorrowerName, R.id.txtShareOwnerCell, R.id.txtShareBorrowerCell, R.id.txtAmount, R.id.txtPercentage, R.id.txtDuration, R.id.txtRemainingDays, R.id.txtEndDate})
        {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View v = convertView;

                for (int i = 0; i < list.size(); i++) {


                    if (v == null) {
                        LayoutInflater vi = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                        v = vi.inflate(R.layout.loan_list_items, null);

                    }


                }



                TextView txtEndDate=(TextView)v.findViewById(R.id.txtEndDate);
                TextView txtRemainingDays=(TextView)v.findViewById(R.id.txtRemainingDays);

                TextView txtCurrentLoanId=(TextView)v.findViewById(R.id.txtCurrentLoanId);

                TextView txtOwnerName=(TextView)v.findViewById(R.id.txtOwnerName);
                TextView txtBorrowerName=(TextView)v.findViewById(R.id.txtBorrowerName);
                TextView txtShareOwnerCell=(TextView)v.findViewById(R.id.txtShareOwnerCell);
                TextView txtShareBorrowerCell=(TextView)v.findViewById(R.id.txtShareBorrowerCell);
                TextView txtAmount=(TextView)v.findViewById(R.id.txtAmount);
                TextView txtPercentage=(TextView)v.findViewById(R.id.txtPercentage);
                TextView txtDuration=(TextView)v.findViewById (R.id.txtDuration);

                txtOwnerName.setText(list.get(position).get(KEY_OWNER_NAME));
                txtBorrowerName.setText(list.get(position).get(KEY_BORROWER_NAME));
                txtCurrentLoanId.setText(list.get(position).get(KEY_LOAN_ID));
                txtShareOwnerCell.setText(list.get(position).get(KEY_OWNER_CELL));
                txtShareBorrowerCell.setText(list.get(position).get(KEY_BORROWER_CELL));
                txtAmount.setText(list.get(position).get(KEY_AMOUNT));
                txtPercentage.setText(list.get(position).get(KEY_PERCENTAGE));
                txtDuration.setText(list.get(position).get(KEY_DURATION));

                txtEndDate.setText(list.get(position).get(KEY_END_DATE));
            //    txtEndDate.setTextColor(Color.RED);

                Log.d("Remain days",""+list.get(position).get(KEY_REMAIN_DAYS));

                String day=list.get(position).get(KEY_REMAIN_DAYS).toString().trim();

            //    String m="Time Expired";
                Log.d("days remain",day);

                if(day.equals("Time Expired")){


                    txtRemainingDays.setText("   ");
                    txtRemainingDays.setTextColor(Color.RED);
                    Log.d("Remain days 2",""+list.get(position).get(KEY_REMAIN_DAYS));


                }
                else if(msg!="Time Expired")
                {
                   // txtRemainingDays.setText(list.get(position).get(KEY_REMAIN_DAYS));
                   txtRemainingDays.setText(msg);
                   //txtRemainingDays.setTextColor(Color.RED);

                }


                else
                {
                    // txtRemainingDays.setText(list.get(position).get(KEY_REMAIN_DAYS));
                    txtRemainingDays.setText(msg);
                    txtRemainingDays.setTextColor(Color.RED);

                }

                return v;

                }
        };
        CustomList.setAdapter(adapter);


    }


    public String RemainingDays(String current_date,String ending_date)
    {

        String s=current_date;
        String e=ending_date;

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

        if (diff<0)
        {
            msg="Time Expired";

        }
        else
        {
            msg=diff+" Days";
        }

        return msg;

    }

    //for back button
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                // app icon in action bar clicked; goto parent activity.
                this.finish();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

}
