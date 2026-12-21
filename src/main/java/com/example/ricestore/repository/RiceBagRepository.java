package com.example.ricestore.repository;

import com.example.ricestore.model.RiceBag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Repository
public class RiceBagRepository {

    private final DynamoDbTable<RiceBag> table;

    public RiceBagRepository(DynamoDbEnhancedClient client, @Value("${app.tables.rice}") String tableName) {
        this.table = client.table(tableName, TableSchema.fromBean(RiceBag.class));
        TableSupport.createIfMissing(table);
    }

    public List<RiceBag> findAll() {
        return table.scan().items().stream()
                .sorted(Comparator.comparing(RiceBag::getName).thenComparing(RiceBag::getWeightKg))
                .toList();
    }

    public Optional<RiceBag> findById(String id) {
        return Optional.ofNullable(table.getItem(Key.builder().partitionValue(id).build()));
    }

    public void save(RiceBag bag) {
        table.putItem(bag);
    }

    public boolean isEmpty() {
        return table.scan().items().stream().findAny().isEmpty();
    }
}
