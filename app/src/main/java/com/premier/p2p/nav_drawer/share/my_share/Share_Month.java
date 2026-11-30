package com.premier.p2p.nav_drawer.share.my_share;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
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
import com.premier.p2p.db_config.MyLoanConfig;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

import es.dmoral.toasty.Toasty;

public class Share_Month extends AppCompatActivity {



    public static final String DATA_URL = "http://android.cseiiuc.cf/p2p/show_month.php";

    public static final String KEY_MONTH = "month";
    ListView CustomList;
    ImageView imgNoData;
    String userCell,getShareType,getYear,getAccountType;
    private ProgressDialog loading;
    int MAX_SIZE=999;
    public String myCell[]=new String[MAX_SIZE];
    public String myMonth[]=new String[MAX_SIZE];



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_share__month);

        getSupportActionBar().setHomeButtonEnabled(true); //for back button
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);//for back button
        getSupportActionBar().setTitle("Month");


        CustomList=(ListView)findViewById(R.id.my_share_month_list);

        SharedPreferences sharedPreferences;

        //Fetching cell from shared preferences
        sharedPreferences =getSharedPreferences(LoginConfig.SHARED_PREF_NAME, Context.MODE_PRIVATE);
        String cell = sharedPreferences.getString(LoginConfig.CELL_SHARED_PREF, "Not Available");
        userCell = cell;

        Log.d("CELL",userCell);


        getShareType=getIntent().getExtras().getString("share_type");
        getAccountType=getIntent().getExtras().getString("account_type");
        getYear=getIntent().getExtras().getString("year");

        getData();
    }


    private void getData() {

        //loading = ProgressDialog.show(this,"Please wait...","Fetching...",false,false);

        //showing progress dialog
        loading = new ProgressDialog(Share_Month.this);
        loading.setIcon(R.drawable.wait_icon);
        loading.setTitle("Loading");
        loading.setMessage("Please wait....");
        loading.show();



        String url = DATA_URL+"?cell="+userCell+"&year="+getYear+"&account_type="+getAccountType+"&share_type="+getShareType;
        Log.d("Month_URL",url);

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
                        Toasty.error(Share_Month.this, "Network Error!", Toast.LENGTH_LONG).show();
                    }
                });

        RequestQueue requestQueue = Volley.newRequestQueue(Share_Month.this);
        requestQueue.add(stringRequest);
    }



    private void showJSON(String response) {



        JSONObject jsonObject = null;
        ArrayList<HashMap<String, String>> list = new ArrayList<HashMap<String, String>>();
        try {
            jsonObject = new JSONObject(response);
            JSONArray result = jsonObject.getJSONArray(MyLoanConfig.JSON_ARRAY);



            if (result.length()==0)
            {
                Toasty.error(Share_Month.this, "No Data Available!", Toast.LENGTH_SHORT).show();
                //imgNoData.setImageResource(R.drawable.nodata);
            }

            for (int i = 0; i < result.length(); i++) {
                JSONObject jo = result.getJSONObject(i);
                String year = jo.getString(KEY_MONTH);


                myMonth[i]=jo.getString(KEY_MONTH);
//                myPercentage[i]=jo.getString(MyLoanConfig.KEY_PERCENTAGE);
//                myDuration[i]=jo.getString(MyLoanConfig.KEY_DURATION);
//                myLoanID[i]=jo.getString(MyLoanConfig.KEY_LOAN_ID);







                HashMap<String, String> user_msg = new HashMap<>();
                user_msg.put(KEY_MONTH, year);


                list.add(user_msg);
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }

        ListAdapter adapter = new SimpleAdapter(
                Share_Month.this, list, R.layout.my_share_month_items,
                new String[]{KEY_MONTH},
                new int[]{R.id.txtMonth});
        CustomList.setAdapter(adapter);



        CustomList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long l) {



                Intent intent=new Intent(Share_Month.this,My_Share_List.class);
                intent.putExtra("month",myMonth[position]);
                intent.putExtra("share_type",getShareType);
                intent.putExtra("account_type",getAccountType);

                startActivity(intent);



            }
        });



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
