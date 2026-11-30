package com.premier.p2p.nav_drawer.full_registration;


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
import android.view.WindowManager;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.premier.p2p.R;
import com.premier.p2p.db_config.LoginConfig;
import com.premier.p2p.db_config.Reg1Config;

import java.util.HashMap;
import java.util.Map;

import customfonts.MyEditText;
import customfonts.MyTextView;
import es.dmoral.toasty.Toasty;


/**
 * A simple {@link Fragment} subclass.
 */
public class Registration_Step1 extends Fragment {

    MyTextView btnNext1;
    MyEditText txtName,txtFname,txtMname,txtAddress,txtPaddress;
    private ProgressDialog loading;

    String userCell;


    public Registration_Step1() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment

        View v= inflater.inflate(R.layout.fragment_registration_step1, container, false);

        btnNext1=(MyTextView)v.findViewById(R.id.btnBankNext);
        txtName=(MyEditText) v.findViewById(R.id.txtLoanId);
        txtFname=(MyEditText)v.findViewById(R.id.txtFname) ;
        txtMname=(MyEditText)v.findViewById(R.id.txtMname) ;
        txtAddress=(MyEditText)v.findViewById(R.id.txtAddress) ;
        txtPaddress=(MyEditText)v.findViewById(R.id.txtPaddsress) ;


        SharedPreferences sharedPreferences;

        //Fetching cell from shared preferences
        sharedPreferences =getContext().getSharedPreferences(LoginConfig.SHARED_PREF_NAME, Context.MODE_PRIVATE);
        String cell = sharedPreferences.getString(LoginConfig.CELL_SHARED_PREF, "Not Available");
        userCell = cell;


        btnNext1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               //call method
               sendDataToserver();


//
//                Intent intent = new Intent(getActivity(), Registration_Step2.class);
//                Toasty.success(getActivity(), "Step 1 successful", Toast.LENGTH_SHORT).show();
//                startActivity(intent);

            }
        });


        return v;

    }




    private void sendDataToserver() {
        //Getting values from edit texts
        final String name = txtName.getText().toString().trim();
        final String fname = txtFname.getText().toString().trim();
        final String mname = txtMname.getText().toString().trim();
        final String address = txtAddress.getText().toString().trim();
        final String paddress = txtPaddress.getText().toString().trim();



        //Checking  field/validation
        if (name.isEmpty()) {
            txtName.setError("Please enter name !");
            requestFocus(txtName);
        } else if (fname.isEmpty()) {
            txtFname.setError("Please enter father's name !");
            requestFocus(txtFname);
        } else if (mname.isEmpty()) {
            txtMname.setError("Please enter your mother's name !");
            requestFocus(txtMname);
        }



        //Checking username field/validation
        else  if (address.isEmpty()) {
            txtAddress.setError("Please enter your present address !");
            requestFocus(txtAddress);
        }

        //Checking username field/validation
        else  if (paddress.isEmpty()) {
            txtPaddress.setError("Please enter your permanent address !");
            requestFocus(txtPaddress);
        }



        //showing progress dialog
        else {
            loading = new ProgressDialog(getActivity());
            loading.setIcon(R.drawable.wait_icon);
            loading.setTitle("Step 1");
            loading.setMessage("Please wait....");
            loading.show();

            //Creating a string request
            StringRequest stringRequest = new StringRequest(Request.Method.POST, Reg1Config.STEP1_URL,
                    new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {


                            //for track response in logcat
                            Log.d("RESPONSE", response);
                            Log.d("RESPONSE", userCell);


                            //If we are getting success from server
                            if (response.equalsIgnoreCase(Reg1Config.STEP1_SUCCESS)) {


                                loading.dismiss();
                                //Starting profile activity


                                Intent intent = new Intent(getActivity(), Registration_Step2.class);
                                Toasty.success(getActivity(), "Step 1 successful", Toast.LENGTH_SHORT).show();
                                startActivity(intent);

                                getActivity().finish();


                            }

                            else if (response.equalsIgnoreCase(Reg1Config.STEP1_ERROR))
                            {

                                loading.dismiss();
                                Toasty.error(getActivity(), "Error!!", Toast.LENGTH_SHORT).show();


                            }

                            else
                            {

                                loading.dismiss();
                                Toasty.error(getActivity(), "Network Error", Toast.LENGTH_SHORT).show();

                            }

                        }
                    },

                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            //You can handle error here if you want

                            Toasty.error(getActivity(), "No Internet Connection or \nThere is an error !!!", Toast.LENGTH_LONG).show();
                            loading.dismiss();
                        }
                    }) {

                @Override
                protected Map<String, String> getParams() throws AuthFailureError {
                    Map<String, String> params = new HashMap<>();
                    //Adding parameters to request

                    params.put(Reg1Config.KEY_NAME, name);
                    params.put(Reg1Config.KEY_FNAME, fname);
                    params.put(Reg1Config.KEY_MNAME, mname);
                    params.put(Reg1Config.KEY_ADDRESS, address);
                    params.put(Reg1Config.KEY_PADDRESS, paddress);
                    params.put(Reg1Config.KEY_CELL, userCell);



                    //returning parameter
                    return params;
                }
            };

            //Adding the string request to the queue
            RequestQueue requestQueue = Volley.newRequestQueue(getActivity());
            requestQueue.add(stringRequest);


        }

    }

    //for request focus

    private void requestFocus(View view) {
        if (view.requestFocus()) {
           getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
    }



    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        //you can set the title for your toolbar here for different fragments different titles
        getActivity().setTitle("Full Registration");


    }


}
