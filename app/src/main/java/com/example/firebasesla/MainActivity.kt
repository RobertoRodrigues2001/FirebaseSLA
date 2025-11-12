package com.example.firebasesla

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.firebasesla.ui.theme.FirebaseSLATheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {

    // Using by lazy "authentication" only gets created when used
    val authentication by lazy {
        FirebaseAuth.getInstance()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FirebaseSLATheme {

                val navController = rememberNavController()
                var startDestination = remember { mutableStateOf("HomePage") }

                // Verify login on start
                LaunchedEffect(Unit) {
                    verifyUserLogin(authentication) { userId ->
                        Log.d("FirebaseAuth", "Utilizador logado: $userId")
                        startDestination.value = "details" // Ou "SignIn" / "HomePage"
                    }
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavigationApp(navController = navController,
                        startDestination = startDestination.value,
                        modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun NavigationApp(navController: NavHostController = rememberNavController(), startDestination: String = "HomePage", modifier: Modifier = Modifier) {

    NavHost(navController = navController, startDestination = startDestination, modifier = modifier) {
        composable("HomePage") {
            HomePageScreen(navController)
        }
        composable("SignIn") {
            LoginScreen(navController)
        }
        composable("SignUp") {
            SignUpScreen(navController)
        }
        composable("details") {
            DetailsScreen(navController)
        }
        composable("settings") {
            SettingsScreen(navController)
        }
    }
}

@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
fun HomePageScreen(navController: NavController) {

    //val screenWidth2 = LocalWindowInfo.current.containerSize
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val titleSize = (screenWidth.value * 0.08f).sp // 8% of Screen Width
    val textSize = (screenWidth.value * 0.037f).coerceAtMost(20f).sp // 8% of Screen Width
    val imgSize = (screenWidth.value * 0.3f).dp

    Box(modifier = Modifier.fillMaxSize()){
        Image(
            painter = painterResource(id = R.drawable.background),
            contentDescription = "Background",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.matchParentSize() )}

    Column (modifier = Modifier.fillMaxWidth().padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally) {

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(Modifier.height(48.dp))

            Text(
                text = "Smart Lab Assistant",
                fontSize = titleSize,
                fontFamily = FontFamily.Cursive,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(Modifier.height(72.dp))

            Box(
                modifier = Modifier.size(imgSize).background(
                    Color.White,
                    shape = androidx.compose.foundation.shape.CircleShape
                ), // ou RoundedCornerShape(16.dp)
                contentAlignment = Alignment.Center
            ) {

                Image(
                    painter = painterResource(id = R.drawable.icon3),
                    contentDescription = "icon3",
                    modifier = Modifier.size(imgSize - 20.dp)
                )  // Adjust size
            }
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Add a button to navigate to the DetailsScreen
            Button(
                onClick = { navController.navigate("SignIn") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Blue.copy(alpha = 0.2f),
                    contentColor = Color.White
                )
            ) {
                Text("Sign In", fontSize = textSize)
            }

            //Add a button to navigate to the SignUpScreen
            Button(
                onClick = { navController.navigate("SignUp") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Blue.copy(alpha = 0.2f),
                    contentColor = Color.White
                )
            ) {
                Text("Sign Up", fontSize = textSize)
            }

            // Add a button to navigate to the DetailsScreen
            Button(
                onClick = { navController.navigate("details") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Blue.copy(alpha = 0.2f),
                    contentColor = Color.White
                )
            ) {
                Text("Continue as a guest", fontSize = textSize)
            }
        }
    }
}

@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
fun LoginScreen(navController: NavController, modifier: Modifier = Modifier) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    val auth = FirebaseAuth.getInstance()

    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val textSize = (screenWidth.value * 0.037f).coerceIn(14f, 16f).sp
    val fieldWidth = (screenWidth.value * 0.8f).dp
    val imgSize = (screenWidth.value * 0.3f).dp
    val titleText = "Sign in to your account"
    val baseSize = screenWidth.value * 0.07f
    val adjustedSize = (baseSize - (titleText.length * 0.1f)).coerceIn(16f, 28f).sp

    Box(modifier = Modifier.fillMaxSize()) {
        // 🔹 Background
        Image(
            painter = painterResource(id = R.drawable.background),
            contentDescription = "Background",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.matchParentSize()
        )

        // 🔹 Credentials Background Container
        Box(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .wrapContentHeight()
                .align(Alignment.Center)
                .background(
                    color = Color.Black.copy(alpha = 0.666f),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(horizontal = 24.dp, vertical = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            // 🔸 Container content
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                // Ícone
                Box(
                    modifier = Modifier
                        .size(imgSize)
                        .background(Color.Transparent, shape = androidx.compose.foundation.shape.CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.icon4),
                        contentDescription = "icon4",
                        modifier = Modifier.size(imgSize)
                    )
                }

                // Título
                Text(
                    text = titleText,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = adjustedSize
                )

                Spacer(Modifier.height(24.dp))

                // Email Label
                Text(
                    text = "Email",
                    modifier = Modifier.align(Alignment.Start),
                    style = TextStyle(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF26E3C1), Color(0xFF2E8DFE), Color(0xFFBF3AE0))
                        )
                    ),
                    fontWeight = FontWeight.Bold,
                    fontSize = textSize * 1.4f
                )

                // Email Field
                TextField(
                    value = email,
                    onValueChange = { email = it },
                    singleLine = true,
                    modifier = Modifier
                        .width(fieldWidth)
                        .clip(RoundedCornerShape(12.dp))
                )

                Spacer(Modifier.height(16.dp))

                // Password Label
                Text(
                    text = "Password",
                    modifier = Modifier.align(Alignment.Start),
                    style = TextStyle(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF26E3C1), Color(0xFF2E8DFE), Color(0xFFBF3AE0))
                        )
                    ),
                    fontWeight = FontWeight.Bold,
                    fontSize = textSize * 1.4f
                )

                // Password Field
                TextField(
                    value = password,
                    onValueChange = { password = it },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .width(fieldWidth)
                        .clip(RoundedCornerShape(12.dp))
                )

                Spacer(Modifier.height(24.dp))

                // 🔸 Login Button
                Button(
                    onClick = {
                        when {
                            email.isBlank() || password.isBlank() -> {
                                message = "Please fill in both fields"
                            }
                            !validateCredentials(email, password) -> {
                                message = "Invalid email or password format"
                            }
                            else -> {
                                auth.signInWithEmailAndPassword(email, password)
                                    .addOnSuccessListener {
                                        Log.d("FirebaseAuth", "Login successful")
                                        message = "Welcome back!"
                                        // Navega para Details ou Home
                                        navController.navigate("details") {
                                            popUpTo("SignIn") { inclusive = true }
                                        }
                                    }
                                    .addOnFailureListener {
                                        Log.e("FirebaseAuth", "Login failed: ${it.message}")
                                        message = "Login failed: ${it.message}"
                                    }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Blue.copy(alpha = 0.25f),
                        contentColor = Color.White
                    )
                ) {
                    Text("Sign In", fontSize = textSize)
                }

                Spacer(Modifier.height(12.dp))

                // Feedback Text
                if (message.isNotBlank()) {
                    Text(
                        text = message,
                        color = if (message.contains("failed", true)) Color.Red else Color.White,
                        fontSize = textSize,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(Modifier.height(16.dp))

                // 🔸 Go Back Button
                Button(
                    onClick = { navController.popBackStack() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Blue.copy(alpha = 0.25f),
                        contentColor = Color.White
                    )
                ) {
                    Text("Go Back", fontSize = textSize)
                }
            }
        }
    }
}

/*@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
fun LoginScreen(navController: NavController, modifier: Modifier = Modifier) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
//    val titleSize = (screenWidth.value * 0.08f).coerceAtMost(28f).sp
    val textSize = (screenWidth.value * 0.037f).coerceIn(14f, 16f).sp
    val fieldWidth = (screenWidth.value * 0.8f).dp
    val imgSize = (screenWidth.value * 0.3f).dp
    val text = "Sign in to your account"
    val baseSize = screenWidth.value * 0.07f
    val adjustedSize = (baseSize - (text.length * 0.1f)).coerceIn(16f, 28f).sp

    Box(modifier = Modifier.fillMaxSize()) {
        // 🔹 Background
        Image(
            painter = painterResource(id = R.drawable.background),
            contentDescription = "Background",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.matchParentSize())

        // 🔹 Credentials Background Container
        Box(modifier = Modifier.fillMaxWidth(0.9f) // occupies 90% of width
            .wrapContentHeight()
            .align(Alignment.Center)
            .background(color = Color.Black.copy(alpha = 0.666f), // black container with 66% transparency
                    shape = RoundedCornerShape(24.dp))
            .padding(horizontal = 24.dp, vertical = 32.dp), // internal space
            contentAlignment = Alignment.Center
        ) {
            // 🔸 Container content
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {

                Box(
                    modifier = Modifier.size(imgSize).background(
                        Color.Transparent,
                        shape = androidx.compose.foundation.shape.CircleShape
                    ), // ou RoundedCornerShape(16.dp)
                    contentAlignment = Alignment.Center
                ) {

                    Image(
                        painter = painterResource(id = R.drawable.icon4),
                        contentDescription = "icon4",
                        modifier = Modifier.size(imgSize)
                    )  // Adjust size
                }

                // Title
                Text(
                    text = "Sign in to your account",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = adjustedSize
                )

                Spacer(Modifier.height(24.dp))

                Text(
                    text = "Email",
                    modifier = Modifier.align(Alignment.Start),
                    style = TextStyle(brush = Brush.linearGradient(colors = listOf(Color(0xFF26E3C1),Color(0xFF2E8DFE),Color(0xFFBF3AE0)))),
                    fontWeight = FontWeight.Bold,
                    fontSize = textSize*1.4
                )

                // TextField Email
                TextField(
                    value = email,
                    onValueChange = { email = it },
//                    label = {
//                        Text(text = "Email",
//                            style = TextStyle(brush = Brush.linearGradient(colors = listOf(Color(0xFF26E3C1),Color(0xFF2E8DFE),Color(0xFFBF3AE0)))))
//                    },
                    singleLine = true,
                    modifier = Modifier.width(fieldWidth).clip(RoundedCornerShape(12.dp)))

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "Password",
                    modifier = Modifier.align(Alignment.Start),
                    style = TextStyle(brush = Brush.linearGradient(colors = listOf(Color(0xFF26E3C1),Color(0xFF2E8DFE),Color(0xFFBF3AE0)))),
                    fontWeight = FontWeight.Bold,
                    fontSize = textSize*1.4
                )
                // TextField Password
                TextField(
                    value = password,
                    onValueChange = { password = it },
                    //label = {Text(text = "Password")},
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.width(fieldWidth).clip(RoundedCornerShape(12.dp))
                )

                Spacer(Modifier.height(24.dp))

                // 🔸 Button Login
                Button(
                    onClick = { Log.d("MEEC", "Click The Button") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Blue.copy(alpha = 0.25f), contentColor = Color.White))
                {
                    Text("Sign In", fontSize = textSize)
                }

                Spacer(Modifier.height(16.dp))

                // 🔸 Button experiment
                Button(
                    onClick = {
                        if (validateCredentials(email, password)) {
                            Log.d("loginCredentials", "Welcome!")
                        } else {
                            Log.d("loginCredentials", "Wrong credentials!")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Blue.copy(alpha = 0.25f),
                        contentColor = Color.White))
                {
                    Text("Login Experiment", fontSize = textSize)
                }

                Spacer(Modifier.height(16.dp))

                // 🔸 Button Return
                Button(
                    onClick = { navController.popBackStack() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Blue.copy(alpha = 0.25f),
                        contentColor = Color.White))
                {
                    Text("Go Back", fontSize = textSize)
                }
            }
        }
    }
}
*/
@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
fun SignUpScreen(navController: NavController, modifier: Modifier = Modifier) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    val auth = FirebaseAuth.getInstance()

    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val textSize = (screenWidth.value * 0.037f).coerceIn(14f, 16f).sp
    val fieldWidth = (screenWidth.value * 0.8f).dp
    val imgSize = (screenWidth.value * 0.3f).dp
    val titleText = "Create your account"
    val baseSize = screenWidth.value * 0.07f
    val adjustedSize = (baseSize - (titleText.length * 0.1f)).coerceIn(16f, 28f).sp

    Box(modifier = Modifier.fillMaxSize()) {
        // 🔹 Background
        Image(
            painter = painterResource(id = R.drawable.background),
            contentDescription = "Background",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.matchParentSize()
        )

        // 🔹 Credentials Background Container
        Box(
            modifier = Modifier
                .fillMaxWidth(0.9f) // occupies 90% of width
                .wrapContentHeight()
                .align(Alignment.Center)
                .background(
                    color = Color.Black.copy(alpha = 0.666f), // black container with 66% transparency
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(horizontal = 24.dp, vertical = 32.dp), // internal space
            contentAlignment = Alignment.Center
        ) {
            // 🔸 Container content
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                // Ícone no topo (mesmo estilo do Login)
                Box(
                    modifier = Modifier
                        .size(imgSize)
                        .background(
                            Color.Transparent,
                            shape = androidx.compose.foundation.shape.CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.icon6),
                        contentDescription = "icon6",
                        modifier = Modifier.size(imgSize)
                    )
                }

                // Title
                Text(
                    text = titleText,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = adjustedSize
                )

                Spacer(Modifier.height(24.dp))

                // EMAIL LABEL
                Text(
                    text = "Email",
                    modifier = Modifier.align(Alignment.Start),
                    style = TextStyle(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF26E3C1),
                                Color(0xFF2E8DFE),
                                Color(0xFFBF3AE0)
                            )
                        )
                    ),
                    fontWeight = FontWeight.Bold,
                    fontSize = textSize * 1.4f
                )

                // TextField Email
                TextField(
                    value = email,
                    onValueChange = { email = it },
                    singleLine = true,
                    modifier = Modifier
                        .width(fieldWidth)
                        .clip(RoundedCornerShape(12.dp))
                )

                Spacer(Modifier.height(16.dp))

                // PASSWORD LABEL
                Text(
                    text = "Password",
                    modifier = Modifier.align(Alignment.Start),
                    style = TextStyle(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF26E3C1),
                                Color(0xFF2E8DFE),
                                Color(0xFFBF3AE0)
                            )
                        )
                    ),
                    fontWeight = FontWeight.Bold,
                    fontSize = textSize * 1.4f
                )

                // TextField Password
                TextField(
                    value = password,
                    onValueChange = { password = it },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .width(fieldWidth)
                        .clip(RoundedCornerShape(12.dp))
                )

                Spacer(Modifier.height(16.dp))

                // CONFIRM PASSWORD LABEL
                Text(
                    text = "Confirm password",
                    modifier = Modifier.align(Alignment.Start),
                    style = TextStyle(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF26E3C1),
                                Color(0xFF2E8DFE),
                                Color(0xFFBF3AE0)
                            )
                        )
                    ),
                    fontWeight = FontWeight.Bold,
                    fontSize = textSize * 1.4f
                )

                // TextField Confirm Password
                TextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .width(fieldWidth)
                        .clip(RoundedCornerShape(12.dp))
                )

                Spacer(Modifier.height(24.dp))

                // 🔸 Button Sign Up
                Button(
                    onClick = {
                        when {
                            !validateCredentials(email, password) -> {
                                message = "Invalid email or password"
                            }
                            password != confirmPassword -> {
                                message = "Passwords do not match"
                            }
                            else -> {
                                auth.createUserWithEmailAndPassword(email, password)
                                    .addOnSuccessListener { result ->
                                        val id = result.user?.uid
                                        val mail = result.user?.email
                                        Log.d("SignUp", "User created: $id - $mail")
                                        message = "Account created successfully!"
                                        navController.navigate("SignIn") {
                                            popUpTo("SignIn") { inclusive = true }
                                        }
                                    }
                                    .addOnFailureListener { exception ->
                                        Log.e("SignUp", "Error: ${exception.message}")
                                        message = "Error: ${exception.message}"
                                    }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Blue.copy(alpha = 0.25f),
                        contentColor = Color.White
                    )
                ) {
                    Text("Sign Up", fontSize = textSize)
                }

                Spacer(Modifier.height(12.dp))

                // Mensagem de feedback
                if (message.isNotBlank()) {
                    Text(
                        text = message,
                        color = Color.White,
                        fontSize = textSize,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(Modifier.height(16.dp))

                // 🔸 Button Return
                Button(
                    onClick = { navController.popBackStack() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Blue.copy(alpha = 0.25f),
                        contentColor = Color.White
                    )
                ) {
                    Text("Go Back", fontSize = textSize)
                }
            }
        }
    }
}

/*@Composable
fun SignUpScreen(auth: FirebaseAuth, navController: NavController) {

    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {

        TextField(value = email, onValueChange = { email = it }, label = { Text("Email") })

        Spacer(Modifier.height(8.dp))

        TextField(value = password,
            onValueChange = { password = it },
            label = { Text("Password") })

        Spacer(Modifier.height(16.dp))

        Button(onClick = {
            auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    message = "Conta criada com sucesso!"
                    navController.navigate("SignIn") // voltar para login
                }
                .addOnFailureListener {
                    message = "Erro: ${it.message}"
                }
        }) {
            Text("Register")
        }

        Spacer(Modifier.height(16.dp))
        Text(message, color = Color.White)
    }
}
*/
@Composable
fun DetailsScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    val user = auth.currentUser
    val userEmail = user?.email ?: "Nenhum usuário logado"

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {

        Text(
            text = if (user != null)
                "Usuário logado como:\n$userEmail"
            else
                "Nenhum usuário logado",
            color = Color.White,
            fontSize = 18.sp,
            modifier = Modifier.padding(vertical = 8.dp),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(24.dp))
        // Add a button to navigate to the SettingsScreen
        Button(onClick = { navController.navigate("settings") }) {
            Text("Go to Settings")
        }

        // 🔹 Botão de Logout
        Button(
            onClick = {
                auth.signOut() // <-- encerra a sessão atual
                navController.navigate("HomePage") {
                    popUpTo("HomePage") { inclusive = true } // limpa histórico
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Red.copy(alpha = 0.3f),
                contentColor = Color.White
            )
        ) {
            Text("Logout")
        }

        //Add a button to return
        Button(onClick = { navController.popBackStack() }) {
            Text("Go Back")
        }
    }
}

@Composable
fun SettingsScreen(navController: NavController) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {

        Text("Settings Screen")

        // Add a button to return
        Button(onClick = { navController.popBackStack() }) {
            Text("Go Back")
        }
    }
}

fun validateCredentials(email: String, password: String): Boolean {
    var isCredentialsValid = true
    //var counter = 0
    if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
        Log.d("loginCredentials", "Must be a valid email!")
        isCredentialsValid = false
    }
    if ( password.length < 8){
        Log.d("loginCredentials","Password needs at least 8 characters!")
        isCredentialsValid = false
    }

    //else
    //    Log.d("loginCredentials","Password greater than 8 characters")
    return isCredentialsValid
}

fun verifyUserLogin(auth : FirebaseAuth, onUserLoggedIn: (String) -> Unit) {
    val user = auth.currentUser
    val id = user?.uid

    if( user != null ){
        Log.d("FirebaseAuth", "User logged: $id")
        onUserLoggedIn(id ?: "")
    }else{
        Log.d("FirebaseAuth", "No user logged in")
    }

}

@Preview(showBackground = true)
@Composable
fun HomePageScreenPreview() {
    FirebaseSLATheme {
        HomePageScreen(navController = rememberNavController())
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    FirebaseSLATheme {
        LoginScreen(navController = rememberNavController())
    }
}

@Preview(showBackground = true)
@Composable
fun SignUpScreenPreview() {
    FirebaseSLATheme {
        SignUpScreen(navController = rememberNavController())
    }
}

//@Preview(showBackground = true)
//@Composable
//fun DetailsScreenPreview() {
//    FirebaseSLATheme {
//        DetailsScreen(navController = rememberNavController())
//    }
//}
//
//@Preview(showBackground = true)
//@Composable
//fun SettingsScreenPreview() {
//    FirebaseSLATheme {
//        SettingsScreen(navController = rememberNavController())
//    }
//}

//@SuppressLint("ConfigurationScreenWidthHeight")
//@Composable
//fun AppTitle() {
//    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
//    val fontSize = (screenWidth.value * 0.08).sp // 8% of Screen Width
//
//    Text(
//        text = "Smart Lab Assistant",
//        fontSize = fontSize,
//        fontFamily = FontFamily.Cursive,
//        fontWeight = FontWeight.Bold,
//        color = Color.White
//    )
//}