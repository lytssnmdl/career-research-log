package com.yutong.careerresearchlog.data.repository

import com.yutong.careerresearchlog.data.local.CompanyDao
import com.yutong.careerresearchlog.data.local.CompanyEntity
import kotlinx.coroutines.flow.Flow

class CompanyRepository(
    private val companyDao: CompanyDao
) {
    fun observeCompanies(): Flow<List<CompanyEntity>> {
        return companyDao.observeCompanies()
    }

    fun observeCompanyById(id: Long): Flow<CompanyEntity?> {
        return companyDao.observeCompanyById(id)
    }

    suspend fun insertCompany(company: CompanyEntity): Long {
        return companyDao.insertCompany(company)
    }

    suspend fun updateCompany(company: CompanyEntity) {
        companyDao.updateCompany(company)
    }

    suspend fun deleteCompanyById(id: Long) {
        companyDao.deleteCompanyById(id)
    }
}