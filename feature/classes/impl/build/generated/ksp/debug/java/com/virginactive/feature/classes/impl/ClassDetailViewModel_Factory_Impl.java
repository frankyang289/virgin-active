package com.virginactive.feature.classes.impl;

import dagger.internal.DaggerGenerated;
import dagger.internal.InstanceFactory;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class ClassDetailViewModel_Factory_Impl implements ClassDetailViewModel.Factory {
  private final ClassDetailViewModel_Factory delegateFactory;

  ClassDetailViewModel_Factory_Impl(ClassDetailViewModel_Factory delegateFactory) {
    this.delegateFactory = delegateFactory;
  }

  @Override
  public ClassDetailViewModel create(String clubId, String classId) {
    return delegateFactory.get(clubId, classId);
  }

  public static Provider<ClassDetailViewModel.Factory> create(
      ClassDetailViewModel_Factory delegateFactory) {
    return InstanceFactory.create(new ClassDetailViewModel_Factory_Impl(delegateFactory));
  }

  public static dagger.internal.Provider<ClassDetailViewModel.Factory> createFactoryProvider(
      ClassDetailViewModel_Factory delegateFactory) {
    return InstanceFactory.create(new ClassDetailViewModel_Factory_Impl(delegateFactory));
  }
}
