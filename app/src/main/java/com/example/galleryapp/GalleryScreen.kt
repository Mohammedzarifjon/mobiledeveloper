/*
 * Домашнее задание №2
 * Улучшение списка картинок
 * Автор: Зарифзода Мухаммадзариф
 */
package com.example.galleryapp

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter

data class Picture(
    val id: Int,
    val author: String,
    val url: String
)

fun generateSamplePictures() = listOf(
    Picture(1, "Alice", "https://picsum.photos/id/1/600/400"),
    Picture(2, "Bob", "https://picsum.photos/id/2/600/400"),
    Picture(3, "Charlie", "https://picsum.photos/id/3/600/400"),
    Picture(4, "Alice", "https://picsum.photos/id/4/600/400"),
    Picture(5, "Diana", "https://picsum.photos/id/5/600/400")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen() {
    var gallery by remember { mutableStateOf(generateSamplePictures()) }
    var searchText by remember { mutableStateOf(TextFieldValue("")) }
    var isGrid by remember { mutableStateOf(false) }

    val filteredGallery = gallery.filter {
        it.author.contains(searchText.text, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            Column(Modifier.fillMaxWidth().padding(8.dp)) {
                Text(text = "Галерея", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    label = { Text("Поиск по автору") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { isGrid = !isGrid }) {
                        Icon(
                            if (isGrid) Icons.Default.List else Icons.Default.GridView,
                            contentDescription = "Переключить режим"
                        )
                    }
                    IconButton(onClick = { gallery = emptyList() }) {
                        Icon(Icons.Default.Clear, contentDescription = "Очистить всё")
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                val newPicture = Picture(
                    id = (gallery.maxOfOrNull { it.id } ?: 0) + 1,
                    author = "New Author",
                    url = "https://picsum.photos/id/${(10..100).random()}/600/400"
                )

                val alreadyExists = gallery.any {
                    it.id == newPicture.id || it.url == newPicture.url
                }

                if (!alreadyExists) {
                    gallery = gallery + newPicture
                }
            }) {
                Icon(Icons.Default.Add, contentDescription = "Добавить")
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier
            .padding(paddingValues)
            .fillMaxSize()) {

            Box(modifier = Modifier.weight(1f)) {
                if (filteredGallery.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Нет изображений")
                    }
                } else {
                    if (isGrid) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp),
                            contentPadding = PaddingValues(8.dp)
                        ) {
                            items(filteredGallery.size) { index ->
                                val picture = filteredGallery[index]
                                PictureItem(picture) {
                                    gallery = gallery.filterNot { it.id == picture.id }
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(8.dp)
                        ) {
                            items(filteredGallery) { picture ->
                                PictureItem(picture) {
                                    gallery = gallery.filterNot { it.id == picture.id }
                                }
                            }
                        }
                    }
                }
            }

            // Автор внизу экрана
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Автор: Зарифзода Мухаммадзариф", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun PictureItem(picture: Picture, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp)
            .clickable { onDelete() },
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = rememberAsyncImagePainter(picture.url),
                contentDescription = picture.author,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = picture.author, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
