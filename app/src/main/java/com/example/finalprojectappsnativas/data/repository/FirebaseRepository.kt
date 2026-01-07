package com.example.finalprojectappsnativas.data.repository

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.example.finalprojectappsnativas.data.model.Institution
import com.example.finalprojectappsnativas.data.model.Report
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream

class FirebaseRepository {
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private val reportsCollection = db.collection("reports")
    private val institutionsCollection = db.collection("institutions")

    /**
     * Guarda un reporte con imagen optimizada para Firebase Storage (Modo Prueba).
     */
    suspend fun saveReport(report: Report, imageUri: Uri?, contentResolver: ContentResolver? = null): Result<Unit> {
        return try {
            var finalReport = report
            
            if (imageUri != null && contentResolver != null) {
                val fileName = "reports/IMG_${System.currentTimeMillis()}.jpg"
                val storageRef = storage.reference.child(fileName)
                
                Log.d("FirebaseRepo", "Procesando imagen para subida...")

                // 1. Decodificar y comprimir la imagen para evitar 'Object does not exist' por timeout
                // y para no agotar la cuota de Firebase con fotos pesadas.
                val inputStream = contentResolver.openInputStream(imageUri)
                val originalBitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()

                if (originalBitmap != null) {
                    val baos = ByteArrayOutputStream()
                    // Comprimimos al 70% para un balance ideal entre calidad y peso (< 1MB)
                    originalBitmap.compress(Bitmap.CompressFormat.JPEG, 70, baos)
                    val data = baos.toByteArray()

                    Log.d("FirebaseRepo", "Subiendo bytes (${data.size / 1024} KB)...")

                    // 2. Patrón continueWithTask: Garantiza que la URL se pida SOLO cuando 
                    // el archivo ya esté confirmado y disponible en el bucket.
                    val downloadUrl = storageRef.putBytes(data)
                        .continueWithTask { task ->
                            if (!task.isSuccessful) {
                                task.exception?.let { throw it }
                            }
                            storageRef.downloadUrl
                        }.await().toString()

                    Log.d("FirebaseRepo", "Subida exitosa. URL generada.")
                    finalReport = report.copy(imageUrl = downloadUrl)
                }
            }
            
            // 3. Guardar en Firestore
            reportsCollection.add(finalReport).await()
            Log.d("FirebaseRepo", "Reporte final guardado en Firestore")
            Result.success(Unit)
            
        } catch (e: Exception) {
            Log.e("FirebaseRepo", "Error en el flujo de envío: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun getReports(): Result<List<Report>> {
        return try {
            val snapshot = reportsCollection.get().await()
            val reports = snapshot.documents.mapNotNull { doc ->
                try {
                    doc.toObject(Report::class.java)?.apply { id = doc.id }
                } catch (e: Exception) {
                    null
                }
            }
            Result.success(reports)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getInstitutions(): Result<List<Institution>> {
        return try {
            val snapshot = institutionsCollection.get().await()
            val institutions = snapshot.documents.mapNotNull { doc ->
                try {
                    doc.toObject(Institution::class.java)?.copy(id = doc.id)
                } catch (e: Exception) {
                    null
                }
            }
            Result.success(institutions)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
