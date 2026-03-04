package dev.iosofatov.order.kafka;

import dev.iosofatov.api.kafka.OrderPaidEvent;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.LongDeserializer;
import org.apache.kafka.common.serialization.LongSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.KafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.mapping.DefaultJacksonJavaTypeMapper;
import org.springframework.kafka.support.mapping.JacksonJavaTypeMapper;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;
import java.util.Map;

@Configuration
public class KafkaConfiguration {

    @Value("${app.kafka.partitions-count:3}")
    private int partitions;

    @Bean
    public NewTopic sentOrdersTopic() {
        return TopicBuilder.name("new_orders")
                .partitions(partitions)
                .replicas(1)
                .build();
    }

    @Bean
    public DefaultKafkaProducerFactory<Long, OrderPaidEvent> orderPaidEventProducerFactory(KafkaProperties properties) {
        Map<String, Object> producerProperties = properties.buildProducerProperties();
        producerProperties.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, LongSerializer.class);
        producerProperties.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JacksonJsonSerializer.class);
        return new DefaultKafkaProducerFactory<>(producerProperties);
    }

    @Bean
    public KafkaTemplate<Long, OrderPaidEvent> orderPaidEventKafkaTemplate(
            DefaultKafkaProducerFactory<Long, OrderPaidEvent> orderPaidEventProducerFactory
    ) {
        return new KafkaTemplate<>(orderPaidEventProducerFactory);
    }

    @Bean
    public ConsumerFactory<Long, Object> commonConsumerFactory(KafkaProperties kafkaProperties) {
        Map<String, Object> props = kafkaProperties.buildConsumerProperties();

        JacksonJsonDeserializer<Object> jacksonDeserializer = new JacksonJsonDeserializer<>();

        DefaultJacksonJavaTypeMapper typeMapper = new DefaultJacksonJavaTypeMapper();
        typeMapper.setTypePrecedence(JacksonJavaTypeMapper.TypePrecedence.TYPE_ID);
        typeMapper.addTrustedPackages("dev.iosofatov.api.kafka");

        jacksonDeserializer.setTypeMapper(typeMapper);

        return new DefaultKafkaConsumerFactory<>(
                props,
                new LongDeserializer(),
                new ErrorHandlingDeserializer<>(jacksonDeserializer)
        );
    }

    @Bean
    public KafkaListenerContainerFactory<?> commonListenerFactory(
            ConsumerFactory<Long, Object> commonConsumerFactory
    ) {
        var factory = new ConcurrentKafkaListenerContainerFactory<Long, Object>();
        factory.setConsumerFactory(commonConsumerFactory);
        return factory;
    }


}
