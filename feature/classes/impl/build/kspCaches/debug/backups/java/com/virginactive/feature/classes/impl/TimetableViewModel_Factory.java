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
public final class TimetableViewModel_Factory {
  private final Provider<ClassesRepository> classesRepositoryProvider;

  private TimetableViewModel_Factory(Provider<ClassesRepository> classesRepositoryProvider) {
    this.classesRepositoryProvider = classesRepositoryProvider;
  }

  public TimetableViewModel get(String clubId) {
    return newInstance(classesRepositoryProvider.get(), clubId);
  }

  public static TimetableViewModel_Factory create(
      Provider<ClassesRepository> classesRepositoryProvider) {
    return new TimetableViewModel_Factory(classesRepositoryProvider);
  }

  public static TimetableViewModel newInstance(ClassesRepository classesRepository, String clubId) {
    return new TimetableViewModel(classesRepository, clubId);
  }
}
