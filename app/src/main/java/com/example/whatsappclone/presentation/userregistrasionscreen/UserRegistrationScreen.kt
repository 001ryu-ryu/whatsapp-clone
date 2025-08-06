package com.example.whatsappclone.presentation.userregistrasionscreen

import android.app.Activity
import android.util.Log
import android.widget.Space
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.whatsappclone.R
import com.example.whatsappclone.presentation.navigation.Routes
import com.example.whatsappclone.presentation.viewmodel.AuthState
import com.example.whatsappclone.presentation.viewmodel.PhoneAuthViewModel

@Composable
fun UserRegistrationScreen(
    navHostController: NavHostController, phoneAuthViewModel: PhoneAuthViewModel = hiltViewModel()
) {
    val state = phoneAuthViewModel.authState.collectAsState()
    val context = LocalContext.current
    val activity = LocalContext.current as Activity
    var isExpanded by remember { mutableStateOf(false) }
    var country by remember { mutableStateOf("India") }
    var countryCode by remember { mutableStateOf("+91") }
    var phoneNumber by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Enter your phone number",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = colorResource(id = R.color.dark_green)
        )
        Spacer(Modifier.height(12.dp))
        Row {
            Text(
                text = "WhatsApp will need to verify your phone number.",
                color = Color.Gray,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = "What's",
                color = colorResource(id = R.color.light_green),
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = "my number?",
                color = colorResource(id = R.color.light_green),
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(Modifier.height(16.dp))

        TextButton(
            onClick = {
                isExpanded = true
            }, modifier = Modifier.fillMaxWidth()
        ) {
            Box(modifier = Modifier.width(230.dp)) {
                Text(
                    text = country,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.align(Alignment.Center)
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = colorResource(id = R.color.light_green),
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
                HorizontalDivider(
                    modifier = Modifier
                        .padding(horizontal = 7.dp)
                        .align(Alignment.BottomCenter)
                        .offset(y = 8.dp), // Move divider below the text
                    thickness = 2.dp, color = colorResource(id = R.color.light_green)
                )
                DropdownMenu(
                    expanded = isExpanded,
                    onDismissRequest = { isExpanded = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOfCountries.forEach { countryName ->
                        DropdownMenuItem(text = { Text(countryName) }, onClick = {
                            country = countryName
                            isExpanded = false
                        })
                    }
                }
            }
        }

        when (state.value) {
            is AuthState.Idle, is AuthState.Loading, is AuthState.CodeSent -> {
                if (state.value is AuthState.CodeSent) {
                    verificationId = (state.value as AuthState.CodeSent).varificationId
                }

                if (verificationId == null) {
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextField(
                            value = countryCode,
                            onValueChange = { countryCode = it },
                            modifier = Modifier.width(70.dp),
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                unfocusedContainerColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = colorResource(id = R.color.dark_green),
                                unfocusedIndicatorColor = colorResource(id = R.color.light_green)
                            )
                        )
                        Spacer(Modifier.width(8.dp))

                        TextField(
                            value = phoneNumber,
                            onValueChange = { phoneNumber = it },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                unfocusedContainerColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = colorResource(id = R.color.dark_green),
                                unfocusedIndicatorColor = colorResource(id = R.color.light_green)
                            )
                        )
                    }
                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (phoneNumber.isNotEmpty()) {
                                val fullPhoneNumber = "$countryCode$phoneNumber"
                                phoneAuthViewModel.sendVerificationCode(fullPhoneNumber, activity)
                            } else {
                                Toast.makeText(context, "Invalid Phone number", Toast.LENGTH_LONG)
                                    .show()
                            }
                        }, shape = RoundedCornerShape(6.dp), colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(id = R.color.dark_green),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Send OTP")
                    }
                    if (state.value is AuthState.Loading) {
                        Spacer(Modifier.height(16.dp))
                        CircularProgressIndicator(
                            color = colorResource(id = R.color.light_green)
                        )
                    }
                } else {

                    // OTP input UI
                    Spacer(Modifier.height(40.dp))
                    Text(
                        text = "Enter otp",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(id = R.color.dark_green)
                    )
                    Spacer(Modifier.height(8.dp))
                    TextField(
                        value = otp,
                        onValueChange = { otp = it },
                        placeholder = { Text(("Enter OTP here")) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = colorResource(R.color.dark_green),
                            unfocusedIndicatorColor = colorResource(R.color.light_green),
                        )
                    )
                    Spacer(Modifier.height(32.dp))

                    Button(
                        onClick = {
                            if (otp.isNotEmpty() && verificationId != null) {
                                phoneAuthViewModel.verifyCode(otp, context)
                            } else {
                                Toast.makeText(context, "OTP invalid", Toast.LENGTH_LONG).show()
                            }
                        }, shape = RoundedCornerShape(6.dp), colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(id = R.color.dark_green),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Verify OTP")
                    }

                    if (state.value is AuthState.Loading) {
                        Spacer(Modifier.height(16.dp))
                        CircularProgressIndicator(
                            color = colorResource(R.color.dark_green)
                        )
                    }
                }
            }

            is AuthState.Success -> {
                Log.d("Phone Auth", "Login successful")
                phoneAuthViewModel.resetAuthState()
                navHostController.navigate(Routes.UserProfileScreen) {
                    popUpTo<Routes.UserRegistrationScreen> {
                        inclusive = true
                    }
                }
            }

            is AuthState.Failure -> {
                Toast.makeText(context, (state.value as AuthState.Failure).error, Toast.LENGTH_LONG).show()
            }
        }
    }
}

val listOfCountries = listOf(
    "India", "Japan", "America", "Germany", "Russia"
)