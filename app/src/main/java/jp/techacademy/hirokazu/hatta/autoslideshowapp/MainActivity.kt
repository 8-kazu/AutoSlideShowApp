package jp.techacademy.hirokazu.hatta.autoslideshowapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

// レイアウト
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Arrangement

// UI部品
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme

// Compose の Modifier
import androidx.compose.ui.unit.dp

// Compose の状態管理
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue


//column
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import kotlinx.coroutines.delay




//pemission
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.shouldShowRationale


//build
import android.os.Build

//spacer
import androidx.compose.foundation.layout.Spacer

//height
import androidx.compose.foundation.layout.height

//uri
import android.net.Uri

//mediastore
import android.provider.MediaStore

import android.content.ContentUris
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.mutableStateListOf
import android.Manifest
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import coil3.compose.rememberAsyncImagePainter

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShowPicture()
        }
    }
}
annotation class ExperimentalPermissionsApi

@Preview(showBackground = true)
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ShowPicture() {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){

    //permission
    val permissionState = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        rememberPermissionState(Manifest.permission.READ_MEDIA_IMAGES)
    } else {
        rememberPermissionState(Manifest.permission.READ_EXTERNAL_STORAGE)
    }


    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (permissionState.status.isGranted) {
            // 権限が付与されている場合の処理
            Text("画像へのアクセスが許可されました")
        } else {
            if (permissionState.status.shouldShowRationale) {
                // 権限リクエストUI
                Text("画像へのアクセス権限を許可してください")
            } else {
                // 永続的に拒否された場合
                Text("画像へのアクセス権限が必要です")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { permissionState.launchPermissionRequest() }) {
                Text("権限を要求")
            }
        }
    }



//makePicturesList
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    val resolver = LocalContext.current.contentResolver

    val imageUriList = remember { mutableStateListOf<Uri>() }

    var listlength = imageUriList.size
    // 画像の情報を取得する
    val cursor = resolver.query(
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI, // データの種類
        null, // 項目（null = 全項目）
        null, // フィルタ条件（null = フィルタなし）
        null, // フィルタ用パラメータ
        null // ソート (nullソートなし）
    )

    if (cursor!!.moveToFirst()) {
        do {
            // indexからIDを取得し、そのIDから画像のURIを取得する
            val fieldIndex = cursor.getColumnIndex(MediaStore.Images.Media._ID)
            val id = cursor.getLong(fieldIndex)

            imageUri =
                ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id)
            imageUri?.let { imageUri ->
                imageUriList.add(imageUri)
            }
        } while (cursor.moveToNext())
    }
    cursor.close()

    //functions
    var CurrentIndex by remember { mutableIntStateOf(0) }
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning) {
        while (isRunning) {
            delay(2000) // 2秒待機
            if(CurrentIndex < listlength - 1) {
                CurrentIndex += 1
            }else{
                CurrentIndex = 0
            }
        }
    }


    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

Row(
modifier = Modifier
.fillMaxWidth()
.padding(top = 16.dp),
horizontalArrangement = Arrangement.SpaceEvenly
) {
    // nextボタン
    Button(
        onClick = {
            if ( CurrentIndex == listlength - 1) {
                // 条件が true のときの処理
                CurrentIndex = 0

            } else {
                // 条件が false のときの処理
                CurrentIndex += 1

            }



        },
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary
        ),
        enabled = !isRunning
    ) {
        Text(
            text = "進む"
        )
    }

    // backボタン
    Button(
        onClick = {

            if(CurrentIndex == 0){

                CurrentIndex = listlength - 1
            } else {CurrentIndex -= 1 }
                  },
        enabled = !isRunning,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )){

                Text(
                    text = "戻る"
                )


        }
}
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
// 再生・停止ボタン
            Button(
                onClick = { if(isRunning){
                    isRunning = false}
                    else {
                        isRunning = true
                }
                 },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                    if(isRunning){
                        Text(text = "停止")}
                    else{
                        Text(text = "再生") }
            }
        }



        var i = 0
        while (i < imageUriList.size) {
            if (i == CurrentIndex) {
                imageUri = imageUriList[i]


                Image(
                    painter = rememberAsyncImagePainter(imageUri),
                    contentDescription = "画像",
                    modifier = Modifier.fillMaxWidth(),
                    contentScale = ContentScale.FillWidth
                )
            }
            i++
        }
    }}}





