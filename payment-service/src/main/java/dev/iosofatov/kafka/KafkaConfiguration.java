package dev.iosofatov.kafka;

import dev.iosofatov.api.kafka.OrderPaidEvent;
import dev.iosofatov.api.kafka.PaymentEvent;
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
import org.springframework.kafka.core.*;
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
        return TopicBuilder.name("payed_orders")
                .partitions(partitions)
                .replicas(1)
                .build();
    }

    @Bean
    public ProducerFactory<Long, PaymentEvent> paymentEventProducerFactory(KafkaProperties properties){
        Map<String, Object> props = properties.buildProducerProperties();
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, LongSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JacksonJsonSerializer.class);
        return new DefaultKafkaProducerFactory<>(props);
    }

    @Bean
    public KafkaTemplate<Long, PaymentEvent> paymentEventKafkaTemplate(
            ProducerFactory<Long, PaymentEvent> producerFactory
    ){
        return new KafkaTemplate<>(producerFactory);
    }

    @Bean
    public ConsumerFactory<Long, OrderPaidEvent> orderPaidEventConsumerFactory(KafkaProperties kafkaProperties) {

        Map<String, Object> props = kafkaProperties.buildConsumerProperties();

        JacksonJsonDeserializer<OrderPaidEvent> jacksonDeserializer = new JacksonJsonDeserializer<>(OrderPaidEvent.class);

        jacksonDeserializer.addTrustedPackages("dev.iosofatov.api.kafka", "dev.iosofatov.order.api.kafka");
        ErrorHandlingDeserializer<OrderPaidEvent> errorHandlingDeserializer =
                new ErrorHandlingDeserializer<>(jacksonDeserializer);
        return new DefaultKafkaConsumerFactory<>(
                props,
                new ErrorHandlingDeserializer<>(new LongDeserializer()),
                errorHandlingDeserializer
        );
    }


    @Bean
    public KafkaListenerContainerFactory<?> paymentListenerContainerFactory(
            ConsumerFactory<Long, OrderPaidEvent> consumerFactory
    ) {
        var factory = new ConcurrentKafkaListenerContainerFactory<Long, OrderPaidEvent>();
        factory.setConsumerFactory(consumerFactory);
        factory.setBatchListener(false);
        return factory;
    }

}