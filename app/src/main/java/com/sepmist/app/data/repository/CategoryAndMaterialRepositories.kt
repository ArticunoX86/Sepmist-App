package com.sepmist.app.data.repository

import com.sepmist.app.data.local.dao.CategoryDao
import com.sepmist.app.data.local.dao.MaterialDao
import com.sepmist.app.data.local.entity.CategoryEntity
import com.sepmist.app.data.local.entity.MaterialEntity
import com.sepmist.app.domain.model.CategoryTreeItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class CategoryRepository(
    private val categoryDao: CategoryDao
) {
    fun getAllCategories(): Flow<List<CategoryEntity>> = categoryDao.getAllCategories()

    fun getActiveCategories(): Flow<List<CategoryEntity>> = categoryDao.getActiveCategories()

    fun getRootCategories(): Flow<List<CategoryEntity>> = categoryDao.getRootCategories()

    fun getSubcategories(parentId: Long): Flow<List<CategoryEntity>> = categoryDao.getSubcategories(parentId)

    suspend fun getCategoryById(id: Long): CategoryEntity? = categoryDao.getCategoryById(id)

    fun getCategoryTree(): Flow<List<CategoryTreeItem>> {
        return categoryDao.getAllCategories().map { allCategories ->
            val rootCategories = allCategories.filter { it.parentCategoryId == null }
            buildTree(rootCategories, allCategories)
        }
    }

    private fun buildTree(
        nodes: List<CategoryEntity>,
        all: List<CategoryEntity>
    ): List<CategoryTreeItem> {
        return nodes.map { category ->
            val children = all.filter { it.parentCategoryId == category.id }
            CategoryTreeItem(
                category = category,
                children = buildTree(children, all),
                productCount = 0
            )
        }
    }

    suspend fun saveCategory(category: CategoryEntity): Long {
        return categoryDao.insert(category)
    }

    suspend fun updateCategory(category: CategoryEntity) {
        categoryDao.update(category)
    }

    suspend fun deleteCategory(category: CategoryEntity): Result<Unit> {
        val productCount = categoryDao.countProductsForCategory(category.id)
        if (productCount > 0) {
            return Result.failure(IllegalStateException("Cannot delete category containing $productCount products. Please reassign or delete products first."))
        }
        categoryDao.delete(category)
        return Result.success(Unit)
    }
}

class MaterialRepository(
    private val materialDao: MaterialDao
) {
    fun getAllMaterials(): Flow<List<MaterialEntity>> = materialDao.getAllMaterials()

    fun getActiveMaterials(): Flow<List<MaterialEntity>> = materialDao.getActiveMaterials()

    fun getMaterialsByGroup(group: String): Flow<List<MaterialEntity>> = materialDao.getMaterialsByGroup(group)

    suspend fun getMaterialById(id: Long): MaterialEntity? = materialDao.getMaterialById(id)

    suspend fun saveMaterial(material: MaterialEntity): Long = materialDao.insert(material)

    suspend fun updateMaterial(material: MaterialEntity) = materialDao.update(material)

    suspend fun deleteMaterial(material: MaterialEntity) = materialDao.delete(material)
}
