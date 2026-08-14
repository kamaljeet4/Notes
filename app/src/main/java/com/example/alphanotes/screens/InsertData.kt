package com.example.alphanotes.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.alphanotes.models.AlphaNote
import com.example.alphanotes.ui.theme.colorBlack
import com.example.alphanotes.ui.theme.colorGrey
import com.example.alphanotes.ui.theme.colorLightGrey
import com.example.alphanotes.ui.theme.colorRed
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore


@Composable
fun InsertData(navHostController: NavHostController, id: String?) {
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val currentUserId = auth.currentUser?.uid ?: ""

    val firebaseDb = FirebaseFirestore.getInstance()
    val notesDbRef = firebaseDb.collection("alphaNotes")

    val title = remember {
        mutableStateOf("")
    }
    val description = remember{
        mutableStateOf("")
    }

    LaunchedEffect(Unit) {
        if (id != "defaultId" && id != null) {
            notesDbRef.document(id).get().addOnSuccessListener { document ->
                val note = document.toObject(AlphaNote::class.java)
                if (note != null) {
                    title.value = note.title
                    description.value = note.description
                }
            }.addOnFailureListener {
                Toast.makeText(context, "Failed to load note", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                contentColor = White,
                containerColor = colorRed,
                shape = RoundedCornerShape(corner = CornerSize(100.dp)),
                onClick = {
                    val currentTitle = title.value.trim()
                    val currentDescription = description.value.trim()

                    if (currentTitle.isEmpty() && currentDescription.isEmpty()) {
                        Toast.makeText(context, "AlphaNote can't be empty!", Toast.LENGTH_SHORT).show()
                    } else {
                        val myNotesId = if (id != "defaultId" && id != null) {
                            id
                        } else {
                            notesDbRef.document().id
                        }

                        val alphaNote = AlphaNote(
                            id = myNotesId,
                            userId = currentUserId,
                            title = currentTitle,
                            description = currentDescription
                        )

                        notesDbRef.document(myNotesId).set(alphaNote).addOnCompleteListener {
                            if (it.isSuccessful) {
                                Toast.makeText(context, "AlphaNote Saved.", Toast.LENGTH_SHORT).show()
                                navHostController.popBackStack()
                            } else {
                                Toast.makeText(context, "Hmm..Something is wrong!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Done,
                    contentDescription = "Add Note"
                )
            }
        }
    ) {

        innerPadding->
        Box(modifier = Modifier.padding(innerPadding)
            .fillMaxSize()
            .background(colorBlack)
        ) {
            Column(
                modifier = Modifier.padding(15.dp)
            ) {
                Text(
                    text = "Insert AlphaNote",
                    style = TextStyle(fontSize = 30.sp),
                    color = White,
                    fontWeight = FontWeight.Bold

                )
                Spacer(modifier = Modifier.height(15.dp))
                TextField(textStyle = TextStyle(color = White),
                    colors = TextFieldDefaults.colors(
                    focusedContainerColor = colorGrey,
                    unfocusedContainerColor = colorGrey,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                    shape = RoundedCornerShape(corner = CornerSize(10.dp)),
                    placeholder = {
                        Text(
                            text = "AlphaNote Title...",
                            style = TextStyle(fontSize = 18.sp),
                            color = colorLightGrey
                        )
                    },
                    value = title.value,
                    onValueChange = {
                        title.value = it

                }, modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(15.dp))
                TextField(textStyle = TextStyle(color = White),
                    colors = TextFieldDefaults.colors(
                    focusedContainerColor = colorGrey,
                    unfocusedContainerColor = colorGrey,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                    shape = RoundedCornerShape(corner = CornerSize(10.dp)),
                    placeholder = {
                        Text(
                            text = "AlphaNote Details...",
                            style = TextStyle(fontSize = 18.sp),
                            color = colorLightGrey
                        )
                    },
                    value = description.value,
                    onValueChange = {
                        description.value = it


                    }, modifier = Modifier.fillMaxWidth().fillMaxHeight(0.6f)
                )
            }

        }
    }
}