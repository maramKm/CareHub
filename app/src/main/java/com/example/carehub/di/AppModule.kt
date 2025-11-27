package com.example.carehub.di

import com.example.carehub.data.datasources.FirebaseAuthDataSource
import com.example.carehub.data.remote.FirestoreService
import com.example.carehub.data.repositories.AuthRepositoryImpl
import com.example.carehub.data.repositories.DoctorRepositoryImpl
import com.example.carehub.data.repositories.PatientRepositoryImpl
import com.example.carehub.data.repositories.ProfileRepositoryImpl
import com.example.carehub.domain.repositories.AuthRepository
import com.example.carehub.domain.repositories.DoctorRepository
import com.example.carehub.domain.repositories.PatientRepository
import com.example.carehub.domain.repositories.ProfileRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseAuthDataSource(
        auth: FirebaseAuth
    ) = FirebaseAuthDataSource(auth)

    @Provides
    @Singleton
    fun provideAuthRepository(
        authDs: FirebaseAuthDataSource,
        db: FirebaseFirestore
    ): AuthRepository = AuthRepositoryImpl(authDs, db)

    @Provides
    @Singleton
    fun provideFirestoreService(
        firestore: FirebaseFirestore
    ): FirestoreService = FirestoreService(firestore)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindPatientRepository(
        impl: PatientRepositoryImpl
    ): PatientRepository

    @Binds
    @Singleton
    abstract fun bindDoctorRepository(
        impl: DoctorRepositoryImpl
    ): DoctorRepository

    @Binds
    @Singleton
    abstract fun bindProfileRepository(
        impl: ProfileRepositoryImpl
    ): ProfileRepository
}
