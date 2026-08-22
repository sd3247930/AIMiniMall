<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  adminProducts,
  createProduct,
  updateProduct,
  deleteProduct,
  updateProductStatus,
  adminCategories,
} from '@/api/admin'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const keyword = ref('')
const categories = ref([])

const dialogVisible = ref(false)
const dialogTitle = ref('')
const saving = ref(false)
const editingId = ref(null)
const formRef = ref()
const form = reactive({
  categoryId: null,
  name: '',
  description: '',
  price: 0,
  stock: 0,
  image: '',
  status: true,
})
const rules = {
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }],
}

async function loadList() {
  loading.value = true
  try {
    const data = await adminProducts({
      page: page.value - 1,
      size,
      keyword: keyword.value || undefined,
    })
    list.value = data.content
    total.value = data.totalElements
  } finally {
    loading.value = false
  }
}

function resetForm() {
  editingId.value = null
  form.categoryId = null
  form.name = ''
  form.description = ''
  form.price = 0
  form.stock = 0
  form.image = ''
  form.status = true
}

function openCreate() {
  resetForm()
  dialogTitle.value = '新增商品'
  dialogVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, {
    categoryId: row.categoryId,
    name: row.name,
    description: row.description,
    price: row.price,
    stock: row.stock,
    image: row.image,
    status: row.status,
  })
  dialogTitle.value = '编辑商品'
  dialogVisible.value = true
}

async function submitForm() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (editingId.value) {
      await updateProduct(editingId.value, { ...form })
    } else {
      await createProduct({ ...form })
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadList()
  } finally {
    saving.value = false
  }
}

async function handleStatusChange(row) {
  try {
    await updateProductStatus(row.id, row.status)
    ElMessage.success(row.status ? '商品已上架' : '商品已下架')
  } catch {
    row.status = !row.status
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除商品「${row.name}」吗？此操作不可恢复。`, '危险操作', {
    type: 'warning',
  })
  await deleteProduct(row.id)
  ElMessage.success('删除成功')
  loadList()
}

function handleSearch() {
  page.value = 1
  loadList()
}

onMounted(async () => {
  categories.value = await adminCategories()
  loadList()
})
</script>

<template>
  <div>
    <div class="toolbar">
      <el-input
        v-model="keyword"
        placeholder="搜索商品名称…"
        clearable
        class="search-input"
        @keyup.enter="handleSearch"
        @clear="handleSearch"
      />
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <div class="spacer" />
      <el-button type="primary" @click="openCreate">新增商品</el-button>
    </div>

    <div class="page-card">
      <el-table v-loading="loading" :data="list">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="图片" width="90">
          <template #default="{ row }">
            <el-image :src="row.image" class="thumb" fit="cover" />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="商品名称" min-width="170" />
        <el-table-column prop="categoryName" label="分类" width="110" />
        <el-table-column label="价格" width="110">
          <template #default="{ row }">
            <span class="price">{{ row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="90" />
        <el-table-column label="上架" width="90">
          <template #default="{ row }">
            <el-switch v-model="row.status" @change="handleStatusChange(row)" />
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" min-width="165" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          :page-size="size"
          v-model:current-page="page"
          @current-change="loadList"
        />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="620px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入商品名称" maxlength="100" />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="form.price" :min="0.01" :precision="2" :step="10" style="width: 200px" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="form.stock" :min="0" :step="10" />
        </el-form-item>
        <el-form-item label="图片地址">
          <el-input v-model="form.image" placeholder="/images/products/product-1.svg 或 https://…" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入商品描述" />
        </el-form-item>
        <el-form-item label="上架">
          <el-switch v-model="form.status" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}

.search-input {
  width: 300px;
}

.spacer {
  flex: 1;
}

.thumb {
  width: 48px;
  height: 48px;
  border-radius: 6px;
}
</style>
