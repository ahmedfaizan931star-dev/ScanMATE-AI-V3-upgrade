package com.synthbyte.scanmate.ui.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.synthbyte.scanmate.data.DocDao
import com.synthbyte.scanmate.data.DocumentWithPages
import com.synthbyte.scanmate.data.Page
import com.synthbyte.scanmate.utils.FileUtils
import com.synthbyte.scanmate.utils.OcrHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DocumentDetailViewModel(
    val dao: DocDao,
    private val context: Context,
    private val docId: Long
) : ViewModel() {
    val documentWithPages: Flow<DocumentWithPages?> = dao.getDocumentWithPages(docId)

    fun setFavorite(id: Long, favorite: Boolean) = viewModelScope.launch(Dispatchers.IO) {
        dao.setFavorite(id, favorite)
    }

    fun setPinned(id: Long, pinned: Boolean) = viewModelScope.launch(Dispatchers.IO) {
        dao.setPinned(id, pinned)
    }

    fun rename(title: String) = viewModelScope.launch(Dispatchers.IO) {
        dao.renameDocument(docId, title.trim().ifBlank { "Untitled Scan" })
    }

    fun updateMeta(category: String, tags: String, workspace: String) = viewModelScope.launch(Dispatchers.IO) {
        dao.updateCategoryTags(docId, category.ifBlank { "General" }, tags, workspace.ifBlank { "Inbox" })
    }

    fun delete(onDeleted: () -> Unit) = viewModelScope.launch(Dispatchers.IO) {
        dao.deleteDocumentById(docId)
        withContext(Dispatchers.Main) { onDeleted() }
    }

    fun updateOcr(text: String) = viewModelScope.launch(Dispatchers.IO) {
        dao.updateOcrText(docId, text)
    }

    fun updatePageImage(pageId: Long, imagePath: String) = viewModelScope.launch(Dispatchers.IO) {
        dao.updatePageImage(pageId, imagePath)
    }

    override fun onCleared() {
        OcrHelper.closeRecognizer()
        super.onCleared()
    }
}

class DocumentDetailViewModelFactory(
    private val dao: DocDao,
    private val context: Context,
    private val docId: Long
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DocumentDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DocumentDetailViewModel(dao, context, docId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
