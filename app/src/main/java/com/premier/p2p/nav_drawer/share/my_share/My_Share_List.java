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

public class My_Share_List extends AppCompatActivity {


    public static final String DATA_URL = "http://android.cseiiuc.cf/p2p/share_list.php";
    public static final String KEY_CELL = "cell";
    public static final String KEY_SHARE_ID = "share_id";
    public static final String KEY_AMOUNT = "amount";
    public static final String KEY_PURPOSE = "purpose";

    ListView myCustomList;
    String userCell;
    private ProgressDialog loading;
    int MAX_SIZE = 999;

    public String myShareId[] = new String[MAX_SIZE];
//    public String myPercentage[] = new String[MAX_SIZE];
  //  public String myDuration[] = new String[MAX_SIZE];
    public String myCell[] = new String[MAX_SIZE];

    String getMonth,getShareType,getAccountType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my__share__list);

        getSupportActionBar().setHomeButtonEnabled(true); //for back button
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);//for back button
        getSupportActionBar().setTitle("Share List");


        myCustomList = (ListView) findViewById(R.id.my_all_share_list);

        getMonth = getIntent().getExtras().getString("month");
        getShareType = getIntent().getExtras().getString("share_type");
        getAccountType = getIntent().getExtras().getString("account_type");

        SharedPreferences sharedPreferences;
        //Fetching cell from shared preferences
        sharedPreferences = getSharedPreferences(LoginConfig.SHARED_PREF_NAME, Context.MODE_PRIVATE);
        String cell = sharedPreferences.getString(LoginConfig.CELL_SHARED_PREF, "Not Available");
        userCell = cell;


        getDataFromServer();

    }


    private void getDataFromServer() {

        //loading = ProgressDialog.show(this,"Please wait...","Fetching...",false,false);

        //showing progress dialog
        loading = new ProgressDialog(My_Share_List.this);
        loading.setIcon(R.drawable.wait_icon);
        loading.setTitle("Loading");
        loading.setMessage("Please wait....");
        loading.show();

         String url = DATA_URL + "?cell=" + userCell + "&month=" + getMonth+"&share_type="+getShareType+"&account_type="+getAccountType;

         Log.d("url",url);

        StringRequest stringRequest = new StringRequest(url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                loading.dismiss();

                Log.d("Response", response);
                showJSON(response);
            }
        },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                        loading.dismiss();
                        Toasty.error(My_Share_List.this, "Network Error!", Toast.LENGTH_LONG).show();
                    }
                });

        RequestQueue requestQueue = Volley.newRequestQueue(My_Share_List.this);
        requestQueue.add(stringRequest);
    }



    private void showJSON(String response) {


        JSONObject jsonObject = null;
        ArrayList<HashMap<String, String>> list = new ArrayList<HashMap<String, String>>();
        try {
            jsonObject = new JSONObject(response);
            JSONArray result = jsonObject.getJSONArray(MyLoanConfig.JSON_ARRAY);


            if (result.length() == 0) {
                Toasty.error(My_Share_List.this, "No Data Available!", Toast.LENGTH_SHORT).show();
                //imgNoData.setImageResource(R.drawable.nodata);
            }

            else {

                for (int i = 0; i < result.length(); i++) {
                    JSONObject jo = result.getJSONObject(i);
                    String share_id_no = jo.getString(KEY_SHARE_ID);
                    String share_purpose = jo.getString(KEY_PURPOSE);
                    String total_amount = jo.getString(KEY_AMOUNT);


                    //String myCell[]=new String[result.length()];
                    //String myCell[]=new String[result.length()];
//                myCell[i]=jo.getString(MyLoanConfig.KEY_CELL);
                    myShareId[i] = jo.getString(KEY_SHARE_ID);
                    myCell[i] = jo.getString(KEY_CELL);
                    // myPercentage[i]=jo.getString(MyLoanConfig.KEY_PERCENTAGE);
//                myDuration[i]=jo.getString(MyLoanConfig.KEY_DURATION);
//                myLoanID[i]=jo.getString(MyLoanConfig.KEY_LOAN_ID);


                    HashMap<String, String> user_msg = new HashMap<>();
                    user_msg.put(KEY_SHARE_ID, "Share ID : " + share_id_no);
                    user_msg.put(KEY_PURPOSE, "Purpose : " + share_purpose);
                    user_msg.put(KEY_AMOUNT, "Amount: " + total_amount);


                    list.add(user_msg);
                }

            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        ListAdapter adapter = new SimpleAdapter(
                My_Share_List.this, list, R.layout.my_share_info_list,
                new String[]{KEY_SHARE_ID, KEY_PURPOSE, KEY_AMOUNT},
                new int[]{R.id.txtShareId, R.id.txtSharePurpose, R.id.txtMyAmount});
        myCustomList.setAdapter(adapter);



        myCustomList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long l) {


                Intent intent = new Intent(My_Share_List.this, Sub_Share_List.class);
                intent.putExtra("share_id", myShareId[position]);
                intent.putExtra("cell", myCell[position]);
                intent.putExtra("share_type", getShareType);
                intent.putExtra("account_type", getAccountType);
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
