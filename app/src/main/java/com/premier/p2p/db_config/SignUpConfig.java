package com.premier.p2p.db_config;

/**
 * Created by Noor Mohammed on 12-May-2017.
 */

public class SignUpConfig {


    //access db from device
    public static final String LOGIN_URL = "http://android.cseiiuc.cf/p2p/signup.php";

    //Keys for email and password as defined in our $_POST['key'] in login.php
    public static final String KEY_FNAME = "fname";
    public static final String KEY_LNAME = "lname";
    public static final String KEY_GENDER = "gender";
    public static final String KEY_EMAIL = "email";
    public static final String KEY_CELL = "cell";
    public static final String KEY_USERNAME = "username";
    public static final String KEY_PASSWORD = "password";


    //for company
    public static final String KEY_COMPANY_NAME = "first_name";
    public static final String KEY_ADDRESS = "address";
    public static final String KEY_TRADE_LICENSE = "trade_license";


    //If server response is equal to this that means login is successful
    public static final String SIGNUP_SUCCESS = "success";
    public static final String USER_EXISTS = "exists";




}


