package com.example.ricestore.repository;

import com.example.ricestore.model.Order;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Repository
public class OrderRepository {

    private final DynamoDbTable<Order> table;

    public OrderRepository(DynamoDbEnhancedClient client, @Value("${app.tables.orders}") String tableName) {
        this.table = client.table(tableName, TableSchema.fromBean(Order.class));
        TableSupport.createIfMissing(table);
    }

    public void save(Order order) {
        table.putItem(order);
    }

    public Optional<Order> find(String userEmail, String orderId) {
        return Optional.ofNullable(table.getItem(
                Key.builder().partitionValue(userEmail).sortValue(orderId).build()));
    }

    /** Newest first. */
    public List<Order> findByUser(String userEmail) {
        return table.query(QueryConditional.keyEqualTo(Key.builder().partitionValue(userEmail).build()))
                .items().stream()
                .sorted(Comparator.comparing(Order::getCreatedAt).reversed())
                .toList();
    }
}
