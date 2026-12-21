package com.example.ricestore.repository;

import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.model.CreateTableEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.model.ProvisionedThroughput;
import software.amazon.awssdk.services.dynamodb.model.ResourceInUseException;

final class TableSupport {
    private TableSupport() {}

    /** Creates the table on first start if it does not exist yet (small provisioned capacity, fine for dev). */
    static <T> void createIfMissing(DynamoDbTable<T> table) {
        try {
            table.createTable(CreateTableEnhancedRequest.builder()
                    .provisionedThroughput(ProvisionedThroughput.builder()
                            .readCapacityUnits(5L).writeCapacityUnits(5L).build())
                    .build());
        } catch (ResourceInUseException ignored) {
            // already exists
        }
    }
}
