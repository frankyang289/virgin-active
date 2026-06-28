package com.virginactive.feature.classes.impl;

import com.virginactive.core.data.repository.ClassesRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class ClassDetailViewModel_Factory {
  private final Provider<ClassesRepository> classesRepositoryProvider;

  private ClassDetailViewModel_Factory(Provider<ClassesRepository> classesRepositoryProvider) {
    this.classesRepositoryProvider = classesRepositoryProvider;
  }

  public ClassDetailViewModel get(String clubId, String classId) {
    return newInstance(classesRepositoryProvider.get(), clubId, classId);
  }

  public static ClassDetailViewModel_Factory create(
      Provider<ClassesRepository> classesRepositoryProvider) {
    return new ClassDetailViewModel_Factory(classesRepositoryProvider);
  }

  public static ClassDetailViewModel newInstance(ClassesRepository classesRepository, String clubId,
      String classId) {
    return new ClassDetailViewModel(classesRepository, clubId, classId);
  }
}
