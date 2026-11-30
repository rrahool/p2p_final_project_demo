package com.premier.p2p.nav_drawer.share.my_share;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.RelativeLayout;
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

import java.util.ArrayList;
import java.util.HashMap;

import es.dmoral.toasty.Toasty;

public class Sub_Share_List extends AppCompatActivity {


    public static final String DATA_URL = "http://android.cseiiuc.cf/p2p/sub_share_list.php";

    public static final String KEY_SHARE_ID = "share_id";
    public static final String KEY_SUB_SHARE_ID = "sub_share_id";
    public static final String KEY_AMOUNT = "amount";
    public static final String KEY_SHARE_NUMBER = "share_number";
    public static final String KEY_STATUS = "status";
    public static final String KEY_CELL = "cell";

    String status;
    ListView myCustomList;
    String userCell;
    private ProgressDialog loading;
    int MAX_SIZE = 999;

    public String myShareId[] = new String[MAX_SIZE];
    public String mySubShareId[] = new String[MAX_SIZE];
    public String myAmount[] = new String[MAX_SIZE];
    public String myShareNumber[] = new String[MAX_SIZE];
    public String myCell[] = new String[MAX_SIZE];
    public String myStatus[] = new String[MAX_SIZE];


    String getKeyShareId,getKeyCell,getShareType,getAccountType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sub__share__list);


        getSupportActionBar().setHomeButtonEnabled(true); //for back button
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);//for back button
        getSupportActionBar().setTitle("Sub Share List");

        myCustomList = (ListView) findViewById(R.id.sub_share_list);

        getKeyShareId= getIntent().getExtras().getString("share_id");
        getKeyCell= getIntent().getExtras().getString("cell");

        getShareType= getIntent().getExtras().getString("share_type");
        getAccountType= getIntent().getExtras().getString("account_type");

       // System.out.println(""+getAccountType);

//        SharedPreferences sharedPreferences;
//        //Fetching cell from shared preferences
//        sharedPreferences = getSharedPreferences(LoginConfig.SHARED_PREF_NAME, Context.MODE_PRIVATE);
//        String cell = sharedPreferences.getString(LoginConfig.CELL_SHARED_PREF, "Not Available");
//        userCell = cell;

        getDataFromServer();

    }


    private void getDataFromServer() {

        //loading = ProgressDialog.show(this,"Please wait...","Fetching...",false,false);

        //showing progress dialog
        loading = new ProgressDialog(Sub_Share_List.this);
        loading.setIcon(R.drawable.wait_icon);
        loading.setTitle("Loading");
        loading.setMessage("Please wait....");
        loading.show();

        String url = DATA_URL + "?cell=" + getKeyCell + "&share_id=" + getKeyShareId+"&account_type="+getAccountType+"&share_type="+getShareType;

        Log.d("sub share url",url);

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
                        Toasty.error(Sub_Share_List.this, "Network Error!", Toast.LENGTH_LONG).show();
                    }
                });

        RequestQueue requestQueue = Volley.newRequestQueue(Sub_Share_List.this);
        requestQueue.add(stringRequest);
    }



    private void showJSON(String response) {


        JSONObject jsonObject = null;
        final ArrayList<HashMap<String, String>> list = new ArrayList<HashMap<String, String>>();
        try {
            jsonObject = new JSONObject(response);
            JSONArray result = jsonObject.getJSONArray(MyLoanConfig.JSON_ARRAY);


            if (result.length() == 0) {
                Toasty.error(Sub_Share_List.this, "No Data Available!", Toast.LENGTH_SHORT).show();
                //imgNoData.setImageResource(R.drawable.nodata);
            } else {

                for (int i = 0; i < result.length(); i++) {
                    JSONObject jo = result.getJSONObject(i);

                    String sub_share_id_no = jo.getString(KEY_SUB_SHARE_ID);
                    //  String share_id_no = jo.getString(KEY_SHARE_ID);
                    String share_number = jo.getString(KEY_SHARE_NUMBER);
                    String total_amount = jo.getString(KEY_AMOUNT);
                    String status = jo.getString(KEY_STATUS);


                    //String myCell[]=new String[result.length()];
                    //String myCell[]=new String[result.length()];

                    myShareId[i] = jo.getString(KEY_SHARE_ID);
                    mySubShareId[i] = jo.getString(KEY_SUB_SHARE_ID);
                    myShareNumber[i] = jo.getString(KEY_SHARE_NUMBER);
                    myAmount[i] = jo.getString(KEY_AMOUNT);
                    myStatus[i] = jo.getString(KEY_STATUS);
                    myCell[i] = jo.getString(KEY_CELL);


                    HashMap<String, String> user_msg = new HashMap<>();
                    user_msg.put(KEY_SUB_SHARE_ID, "Sub Share ID : " + sub_share_id_no);
                    user_msg.put(KEY_AMOUNT, "Amount : " + total_amount);
                    user_msg.put(KEY_SHARE_NUMBER, "No. of share: " + share_number);

                    user_msg.put(KEY_STATUS,status);

                    list.add(user_msg);
                }

            }

            } catch(JSONException e){
                e.printStackTrace();
            }


     //   MyTextView txtCurrentSubShareId=(MyTextView)findViewById(R.id.txtCurrentSubShareId);



        final ListAdapter adapter = new SimpleAdapter(
                Sub_Share_List.this, list, R.layout.sub_share_list_items,
                new String[]{KEY_SUB_SHARE_ID, KEY_AMOUNT, KEY_SHARE_NUMBER},
                new int[]{R.id.txtCurrentSubShareId, R.id.txtShareAmount, R.id.txtShareQuantity}) {

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View v = convertView;


                for (int i = 0; i < list.size(); i++) {


                    if (v == null) {
                        LayoutInflater vi = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                        v = vi.inflate(R.layout.sub_share_list_items, null);

                    }


                }

                RelativeLayout rl=(RelativeLayout)v.findViewById(R.id.relative_list);
                    TextView txtSubShareId = (TextView) v.findViewById(R.id.txtCurrentSubShareId);
                    TextView txtAmount = (TextView) v.findViewById(R.id.txtShareAmount);
                    TextView txtQuantity = (TextView) v.findViewById(R.id.txtShareQuantity);
                    ImageView imgStatus=(ImageView)v.findViewById(R.id.imageStatus);


                if(list.get(position).get(KEY_STATUS).equals("1")){


                    imgStatus.setImageResource(R.drawable.right_mark);
                }

                if(list.get(position).get(KEY_STATUS).equals("0")){


                    imgStatus.setImageResource(R.drawable.not_active);
                }



                txtSubShareId.setText(list.get(position).get(KEY_SUB_SHARE_ID));
                txtAmount.setText(list.get(position).get(KEY_AMOUNT));
                txtQuantity.setText(list.get(position).get(KEY_SHARE_NUMBER));






                return v;


            }



        };




                myCustomList.setAdapter(adapter);




                myCustomList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(AdapterView<?> adapterView, View view, int position, long l) {


                        Intent intent = new Intent(Sub_Share_List.this, Sub_Share_Details.class);
                        intent.putExtra("share_id", myShareId[position]);
                        intent.putExtra("sub_share_id", mySubShareId[position]);
                        intent.putExtra("share_amount", myAmount[position]);
                        intent.putExtra("share_number", myShareNumber[position]);
                        intent.putExtra("status", myStatus[position]);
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

