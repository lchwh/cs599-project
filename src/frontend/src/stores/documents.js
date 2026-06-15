import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { uploadDocumentWithProgress } from '../api/index.js'

export const useDocumentStore = defineStore('documents', () => {
  const documents = ref([])
  const uploading = ref(false)
  const error = ref('')
  const uploadProgress = ref(0)

  const docCount = computed(() => documents.value.length)

  async function upload(file) {
    uploading.value = true
    error.value = ''
    uploadProgress.value = 0
    try {
      const result = await uploadDocumentWithProgress(file,
        (pct) => { uploadProgress.value = pct }
      )
      documents.value.push(result)
      return result
    } catch (e) {
      error.value = '上传失败: ' + e.message
      throw e
    } finally {
      uploading.value = false
      uploadProgress.value = 0
    }
  }

  function remove(id) {
    documents.value = documents.value.filter(d => d.id !== id)
  }

  return { documents, uploading, error, uploadProgress, docCount, upload, remove }
})
