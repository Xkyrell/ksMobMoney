package me.xkyrell.ksmobmoney.config.serializer;

public interface PolymorphicType<T> {

    String getDiscriminator();

    Class<? extends T> getType();

}
