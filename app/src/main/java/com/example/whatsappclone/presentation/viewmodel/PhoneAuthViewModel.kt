package com.example.whatsappclone.presentation.viewmodel

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.whatsappclone.model.PhoneAuthUser
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.database.FirebaseDatabase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import androidx.core.content.edit
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import java.io.ByteArrayOutputStream

@HiltViewModel
class PhoneAuthViewModel @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val database: FirebaseDatabase
) : ViewModel() {
    var authState = MutableStateFlow<AuthState>(AuthState.Idle)
        private set

    private val userRef = database.reference.child("users")

    fun sendVerificationCode(phoneNumber: String, activity: Activity) {
        authState.value = AuthState.Loading

        val option = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) {
                super.onCodeSent(id, token)
                Log.d("Phone Auth", "onCodeSent ver Id : $id")
                authState.value = AuthState.CodeSent(id)
            }

            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                signInWithCredential(credential, activity)
            }

            override fun onVerificationFailed(exception: FirebaseException) {
                Log.e("Phone Auth", "verify failed: ${exception.message}")
                authState.value =
                    AuthState.Failure(exception.message ?: "Verification failed for some reason")
            }
        }

        val phoneAuthOptions = PhoneAuthOptions.newBuilder(firebaseAuth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(120L, TimeUnit.SECONDS)
            .setActivity(activity) // reference of current screen where the process of OTP is going on
            .setCallbacks(option)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(phoneAuthOptions)
    }

    private fun signInWithCredential(credential: PhoneAuthCredential, context: Context) {
        authState.value = AuthState.Loading
        firebaseAuth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = firebaseAuth.currentUser
                    val phoneAuthUser = PhoneAuthUser(
                        userId = user?.uid ?: "",
                        phoneNumber = user?.phoneNumber ?: ""
                    )

                    markUserAsSignedIn(context)
                    authState.value = AuthState.Success(phoneAuthUser)

                    fetchUserProfile(user?.uid ?: "")
                } else {
                    authState.value = AuthState.Failure(
                        task.exception?.message ?: "Some error happened while signing in"
                    )
                }
            }
    }

    private fun fetchUserProfile(userId: String) {
        val userRef = userRef.child(userId)
        userRef.get()
            .addOnSuccessListener { dataSnapshot ->
                if (dataSnapshot.exists()) {
                    val userProfile = dataSnapshot.getValue(PhoneAuthUser::class.java)
                    if (userProfile != null) {
                        authState.value = AuthState.Success(userProfile)
                    }
                }
            }
            .addOnFailureListener { exception ->
                Log.e("Phone Auth", exception.toString())
                authState.value = AuthState.Failure(exception.message ?: "User not found")
            }
    }

    private fun markUserAsSignedIn(context: Context) {
        val sharedPreference = context.getSharedPreferences(
            "app_prefs",
            Context.MODE_PRIVATE
        ) // this app_prefs file will be exposed to this app only
        sharedPreference.edit { putBoolean("isSignedIn", true) }
    }

    fun verifyCode(otp: String, context: Context) {
        val currentAuthState = authState.value
        if (currentAuthState !is AuthState.CodeSent || currentAuthState.varificationId.isEmpty()) {
            Log.e("Phone Auth", "Attempting OTP verification without a verification Id")
            authState.value = AuthState.Failure("Verification not started or invalid id")
            return
        }

        val credential = PhoneAuthProvider.getCredential(currentAuthState.varificationId, otp)
        signInWithCredential(credential, context)
    }

    fun saveUserProfile(userId: String, name: String, status: String, profileImage: Bitmap?) {
        val database = FirebaseDatabase.getInstance().reference
        val encodedImage = profileImage?.let {
            convertBitmapToBase64(it)
        }
        val userProfile = PhoneAuthUser(
            userId = userId,
            name = name,
            status = status,
            phoneNumber = Firebase.auth.currentUser?.phoneNumber ?: "",
            profileImage = encodedImage
        )
        database.child("users").child(userId).setValue(userProfile)
    }

    private fun convertBitmapToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT) // Base64 -> binary data to text
    }

    fun resetAuthState() {
        authState.value = AuthState.Idle
    }

    fun signOut(activity: Activity) {
        firebaseAuth.signOut()
        val sharedPreference = activity.getSharedPreferences("app_prefs", Activity.MODE_PRIVATE)
        sharedPreference.edit { putBoolean("isSignedIn", false) }
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class CodeSent(val varificationId: String) : AuthState()
    data class Success(val user: PhoneAuthUser) : AuthState()
    data class Failure(val error: String) : AuthState()
}
