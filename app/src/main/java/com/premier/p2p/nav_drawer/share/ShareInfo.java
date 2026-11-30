package com.premier.p2p.nav_drawer.share;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.premier.p2p.R;
import com.premier.p2p.company.CompanyHome;
import com.premier.p2p.db_config.LendMoneyConfig;
import com.premier.p2p.db_config.LoginConfig;
import com.premier.p2p.nav_drawer.Main_Nav;

import java.util.HashMap;
import java.util.Map;

import customfonts.MyEditText;
import es.dmoral.toasty.Toasty;

public class ShareInfo extends AppCompatActivity {


    ProgressDialog loading;
    int count;

    Button btnMyshare,btnSubmit,btnAddMore;
    MyEditText txtAmount,txtShareNo,txtAmount2,txtShareNo2,txtAmount3,txtShareNo3;


    String getTotalAmount,getPurpose,share_type;

    String ShareType;

    public static final String SUB_SHARE_SUBMIT_URL = "http://android.cseiiuc.cf/p2p/sub_share_submit.php";
    public static final String KEY_AMOUNT = "amount";
    public static final String KEY_SHARE_NUMBER = "share_number";
    public static final String KEY_SHARE_TYPE = "share_type";

    public static final String SHARE_SUBMIT_URL= "http://android.cseiiuc.cf/p2p/share_submit.php";
    public static final String KEY_TOTAL_AMOUNT = "total_amount";
    public static final String KEY_PURPOSE = "purpose";
    public static final String KEY_CELL = "cell";


    String userCell;
    LinearLayout share1,share2,share3,share4,share5;

    int amount, total_amount,shareNo,amount2,shareNo2,amount3,shareNo3,grandTotal=0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_share_info);

        share1=(LinearLayout)findViewById(R.id.share1);
        share2=(LinearLayout)findViewById(R.id.share2);
        share3=(LinearLayout)findViewById(R.id.share3);
        share4=(LinearLayout)findViewById(R.id.share4);
        share5=(LinearLayout)findViewById(R.id.share5);

        btnAddMore=(Button) findViewById(R.id.btnAdd);

        share2.setVisibility(View.INVISIBLE);
        share3.setVisibility(View.INVISIBLE);
        share4.setVisibility(View.INVISIBLE);
        share5.setVisibility(View.INVISIBLE);

        btnMyshare=(Button)findViewById(R.id.btnMyShare);
        btnSubmit=(Button)findViewById(R.id.btnSubmit);

        txtAmount=(MyEditText)findViewById(R.id.txtAmount1);
        txtShareNo=(MyEditText)findViewById(R.id.txtShareNo1);

        txtAmount2=(MyEditText)findViewById(R.id.txtAmount2);
        txtShareNo2=(MyEditText)findViewById(R.id.txtShareNo2);

        txtAmount3=(MyEditText)findViewById(R.id.txtAmount3);
        txtShareNo3=(MyEditText)findViewById(R.id.txtShareNo3);


        ShareType=getIntent().getExtras().getString("share_type");

        getTotalAmount=getIntent().getExtras().getString("total_amount");
        getPurpose=getIntent().getExtras().getString("purpose");

        btnMyshare.setText("Total Amount: "+getTotalAmount);

        total_amount=Integer.parseInt(getTotalAmount);

        getSupportActionBar().setHomeButtonEnabled(true); //for back button
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);//for back button
        getSupportActionBar().setTitle("Share");


        //share type
        share_type=ShareType;

        count=1;
        btnAddMore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {


                share2.setVisibility(View.VISIBLE);
                count++;
                Log.d("Count",""+count);

                if(count==3)
                {
                    share3.setVisibility(View.VISIBLE);
                }

                if(count>=4)
                {
                    Toasty.warning(ShareInfo.this, "Can't create more than 3 sub share", Toast.LENGTH_SHORT).show();
                }


            }
        });




        SharedPreferences sharedPreferences;
        //Fetching cell from shared preferences
        sharedPreferences =getSharedPreferences(LoginConfig.SHARED_PREF_NAME, Context.MODE_PRIVATE);
        String cell = sharedPreferences.getString(LoginConfig.CELL_SHARED_PREF, "Not Available");
        userCell = cell;


        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Toast.makeText(ShareInfo.this, "Please wait!", Toast.LENGTH_LONG).show();

                //a=amount and s=no of share
                 String a1=txtAmount.getText().toString().trim();
                 String s1=txtShareNo.getText().toString().trim();

                String a2=txtAmount2.getText().toString().trim();
                String s2=txtShareNo2.getText().toString().trim();

                String a3=txtAmount3.getText().toString().trim();
                String s3=txtShareNo3.getText().toString().trim();

                if(a1.isEmpty() && s1.isEmpty())
                {
                    a1="0";
                    s1="0";
                }


                if(a2.isEmpty() && s2.isEmpty())
                {
                    a2="0";
                    s2="0";
                }

                if(a3.isEmpty() && s3.isEmpty())
                {
                    a3="0";
                    s3="0";
                }


                Log.d("value1",a1+"  "+s1);

                Log.d("value2",a2+"  "+s2);

                Log.d("value3",a3+"  "+s3);


                 amount=Integer.parseInt(a1);
                 shareNo=Integer.parseInt(s1);

                 amount2=Integer.parseInt(a2);
                 shareNo2=Integer.parseInt(s2);

                 amount3=Integer.parseInt(a3);
                 shareNo3=Integer.parseInt(s3);

                Log.d("value1",amount+"  "+shareNo);
                Log.d("value2",amount2+"  "+shareNo2);
                Log.d("value3",amount3+"  "+shareNo3);

                int grandTotal=(amount*shareNo)+(amount2*shareNo2)+(amount3*shareNo3);

                if(total_amount>grandTotal)
                {
                    Toasty.info(ShareInfo.this, "Total Amount of Money Can not less than "+getTotalAmount, Toast.LENGTH_SHORT).show();
                }

                else if (total_amount<grandTotal)
                {
                    Toasty.info(ShareInfo.this, "Total Amount of Money Can not greater than "+getTotalAmount, Toast.LENGTH_SHORT).show();
                }




                else if(total_amount==grandTotal)
                {



                    AlertDialog.Builder builder = new AlertDialog.Builder(ShareInfo.this);

                    new AlertDialog.Builder(ShareInfo.this)
                            .setIcon(R.drawable.loading)
                            .setMessage("Want to submit ?")
                            .setCancelable(false)
                            .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int which) {

                                    //create share id first
                                    sendData();




                                    //than create sub share id

                                    //use for pausing another process because of u must need some time to perform multiple task at a time
                                    for(int i=0;i<=50000;i++)
                                    {
                                        //System.out.println(i+"pause");
                                    }
//use for pausing another process because of u must need some time to perform multiple task ata time
                                    if(amount!=0 && shareNo!=0)
                                    {
                                        sendDataToServer(amount, shareNo,1);
                                    }

//use for pausing another process because of u must need some time to perform multiple task ata time
//                                    for(int i=0;i<=50000;i++)
//                                    {
//                                        //System.out.println(i+"pause");
//                                    }

                                    if(amount2!=0 && amount2!=0)
                                    {
                                        sendDataToServer(amount2, shareNo2,2);
                                    }

//pause
//                                    for(int i=0;i<=50000;i++)
//                                    {
//                                        //System.out.println(i+"pause");
//                                    }

                                    if(amount3!=0 && shareNo3!=0) {
                                        sendDataToServer(amount3, shareNo3,3);
                                    }


                                    dialog.cancel();

                                    if (ShareType.equals("company"))
                                    {
                                        Intent intent=new Intent(ShareInfo.this, CompanyHome.class);
                                        startActivity(intent);
                                    }

                                    else
                                    {
                                        Intent intent=new Intent(ShareInfo.this, Main_Nav.class);
                                        startActivity(intent);
                                    }


                                }
                            })
                            .setNegativeButton("No", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int which) {
                                    // Perform Your Task Here--When No is pressed
                                    dialog.cancel();
                                }
                            }).show();





                }

                else
                {
                    Toasty.info(ShareInfo.this, "Something Wrong", Toast.LENGTH_SHORT).show();
                }



            }
        });





    }


    //Method for send data to remote server
    public void sendDataToServer(int a, int s, final int count)
    {
        final  String user_amount=String.valueOf(a);
        final String noOfShare=String.valueOf(s);

        if (user_amount.isEmpty())
        {
            Toasty.info(this, "Amount Can not empty!", Toast.LENGTH_SHORT).show();

        }


        else if (noOfShare.isEmpty())
        {
            Toasty.info(this, "share number can not empty!", Toast.LENGTH_SHORT).show();

        }



        else
        {
//            loading = new ProgressDialog(ShareInfo.this);
//            loading.setIcon(R.drawable.wait_icon);
//            loading.setTitle("Share");
//            loading.setMessage("Please wait....");
//            loading.show();



            //Creating a string request
            StringRequest stringRequest = new StringRequest(Request.Method.POST, SUB_SHARE_SUBMIT_URL,
                    new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {


                            //for track response in logcat
                            Log.d("RESPONSE", response);
                            Log.d("RESPONSE", userCell);

//                            loading.dismiss();

                            //If we are getting success from server
                            if (response.equalsIgnoreCase(LendMoneyConfig.LEND_SUCCESS)) {


                               // loading.dismiss();
                                //Starting profile activity


                                // Intent intent = new Intent(getActivity(), Registration_Step2.class);
                                Toasty.success(ShareInfo.this, " Successfully created sub share "+count, Toast.LENGTH_SHORT).show();
                                //startActivity(intent);
//                               loading.dismiss();
                                //for pause
//                                for (int i = 0; i < 50000; i++) {
//
//
//                                }
////                                //Going from one fragment to another fragment
//                                FragmentTransaction t = getFragmentManager().beginTransaction();
//                                Fragment mFrag = new My_Loan();       //Fagment class name
//                                t.replace(R.id.content_frame, mFrag); //main content layout
//                                t.commit();
//                                //Going from one fragment to another fragment


                            }

                            else if (response.equalsIgnoreCase(LendMoneyConfig.LEND_ERROR))
                            {

  //                              loading.dismiss();
                                Toasty.error(ShareInfo.this, "Error!!", Toast.LENGTH_SHORT).show();


                            }

                            else
                            {

    //                            loading.dismiss();
                                Toasty.error(ShareInfo.this, "Network Error", Toast.LENGTH_SHORT).show();

                            }

                        }
                    },

                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            //You can handle error here if you want

                            Toasty.error(ShareInfo.this, "No Internet Connection or \nThere is an error !!!", Toast.LENGTH_LONG).show();
      //                      loading.dismiss();
                        }
                    }) {

                @Override
                protected Map<String, String> getParams() throws AuthFailureError {
                    Map<String, String> params = new HashMap<>();
                    //Adding parameters to request

                    params.put(KEY_AMOUNT, user_amount);
                    params.put(KEY_SHARE_NUMBER, noOfShare);
                    params.put(KEY_PURPOSE, getPurpose);
                    params.put(KEY_TOTAL_AMOUNT, getTotalAmount);
                    params.put(KEY_CELL, userCell);


                    //returning parameter
                    return params;
                }
            };

            //Adding the string request to the queue
            RequestQueue requestQueue = Volley.newRequestQueue(ShareInfo.this);
            requestQueue.add(stringRequest);




        }

    }






    //Method for send data to remote server
    public void sendData()
    {
//        final  String user_amount=String.valueOf(a);
//        final String noOfShare=String.valueOf(s);



        if (getPurpose.isEmpty())
        {
            Toasty.info(this, "Purpose Can not empty!", Toast.LENGTH_SHORT).show();

        }


        else if (getTotalAmount.isEmpty())
        {
            Toasty.info(this, "Amount Can not empty!", Toast.LENGTH_SHORT).show();

        }



        else
        {
            loading = new ProgressDialog(ShareInfo.this);
            loading.setIcon(R.drawable.wait_icon);
//            loading.setTitle("Share");
            loading.setMessage("Please wait....");
            loading.show();



            //Creating a string request
            StringRequest stringRequest = new StringRequest(Request.Method.POST, SHARE_SUBMIT_URL,
                    new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {


                            //for track response in logcat
                            Log.d("RESPONSE", response);
                            Log.d("RESPONSE", userCell);

//                            loading.dismiss();

                            //If we are getting success from server
                            if (response.equalsIgnoreCase(LendMoneyConfig.LEND_SUCCESS)) {


                                loading.dismiss();
                                //Starting profile activity


                                //Intent intent = new Intent(ShareInfo.this, AddShare.class);
                                Toasty.success(ShareInfo.this, " Successful", Toast.LENGTH_SHORT).show();
                                //startActivity(intent);




//
//                                try {
//                                    TimeUnit.SECONDS.sleep(1);
//                                } catch (InterruptedException e) {
//                                    e.printStackTrace();
//                                }



//                                try {
//                                    wait(1000);
//                                } catch (InterruptedException e) {
//                                    e.printStackTrace();
//                                }

//                                //Going from one fragment to another fragment
//                                FragmentTransaction t = getFragmentManager().beginTransaction();
//                                Fragment mFrag = new My_Loan();       //Fagment class name
//                                t.replace(R.id.content_frame, mFrag); //main content layout
//                                t.commit();
//                                //Going from one fragment to another fragment


                            }

                            else if (response.equalsIgnoreCase(LendMoneyConfig.LEND_ERROR))
                            {

                               loading.dismiss();
                                Toasty.error(ShareInfo.this, "Error!!", Toast.LENGTH_SHORT).show();


                            }

                            else
                            {

                                loading.dismiss();
                                Toasty.error(ShareInfo.this, "Network Error", Toast.LENGTH_SHORT).show();

                            }

                        }
                    },

                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            //You can handle error here if you want

                            Toasty.error(ShareInfo.this, "No Internet Connection or \nThere is an error !!!", Toast.LENGTH_LONG).show();
                            loading.dismiss();
                        }
                    }) {

                @Override
                protected Map<String, String> getParams() throws AuthFailureError {
                    Map<String, String> params = new HashMap<>();
                    //Adding parameters to request

                    params.put(KEY_PURPOSE, getPurpose);
                    params.put(KEY_TOTAL_AMOUNT, getTotalAmount);
                    params.put(KEY_CELL, userCell);
                    params.put(KEY_SHARE_TYPE, share_type);
                    //returning parameter
                    return params;
                }
            };

            //Adding the string request to the queue
            RequestQueue requestQueue = Volley.newRequestQueue(ShareInfo.this);
            requestQueue.add(stringRequest);




        }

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
