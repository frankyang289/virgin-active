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
public final class TimetableViewModel_Factory_Impl implements TimetableViewModel.Factory {
  private final TimetableViewModel_Factory delegateFactory;

  TimetableViewModel_Factory_Impl(TimetableViewModel_Factory delegateFactory) {
    this.delegateFactory = delegateFactory;
  }

  @Override
  public TimetableViewModel create(String clubId) {
    return delegateFactory.get(clubId);
  }

  public static Provider<TimetableViewModel.Factory> create(
      TimetableViewModel_Factory delegateFactory) {
    return InstanceFactory.create(new TimetableViewModel_Factory_Impl(delegateFactory));
  }

  public static dagger.internal.Provider<TimetableViewModel.Factory> createFactoryProvider(
      TimetableViewModel_Factory delegateFactory) {
    return InstanceFactory.create(new TimetableViewModel_Factory_Impl(delegateFactory));
  }
}
