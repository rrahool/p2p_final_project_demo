package com.premier.p2p.db_config;

/**
 * Created by Noor Mohammed on 5/19/2016.
 */
public class LoginConfig {

    //from emulator
    //public static final String LOGIN_URL = "http://10.0.2.2/Android/LoginLogout/login.php";


    //access db from device
    public static final String LOGIN_URL = "http://android.cseiiuc.cf/p2p/login.php";

    //Keys for email and password as defined in our $_POST['key'] in login.php
    public static final String KEY_CELL = "cell";
    public static final String KEY_PASSWORD = "password";


    //If server response is equal to this that means login is successful
    public static final String LOGIN_SUCCESS = "success";

    public static final String LOGIN_ADMIN = "admin";

    public static final String LOGIN_COMPANY = "company";

    //Keys for Sharedpreferences
    //This would be the name of our shared preferences
    public static final String SHARED_PREF_NAME = "myloginapp";

    //This would be used to store the email of current logged in user
    public static final String CELL_SHARED_PREF = "cell";

    //We will use this to store the boolean in sharedpreference to track user is loggedin or not
    public static final String LOGGEDIN_SHARED_PREF = "loggedin";

}
