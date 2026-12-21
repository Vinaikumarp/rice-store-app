package com.example.ricestore.repository;

import com.example.ricestore.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Expression;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.PutItemEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;

import java.util.Optional;

@Repository
public class UserRepository {

    private final DynamoDbTable<User> table;

    public UserRepository(DynamoDbEnhancedClient client, @Value("${app.tables.users}") String tableName) {
        this.table = client.table(tableName, TableSchema.fromBean(User.class));
        TableSupport.createIfMissing(table);
    }

    public Optional<User> findByEmail(String email) {
        return Optional.ofNullable(table.getItem(Key.builder().partitionValue(email).build()));
    }

    /** @return false if a user with that email already exists */
    public boolean createIfAbsent(User user) {
        try {
            table.putItem(PutItemEnhancedRequest.builder(User.class)
                    .item(user)
                    .conditionExpression(Expression.builder()
                            .expression("attribute_not_exists(email)").build())
                    .build());
            return true;
        } catch (ConditionalCheckFailedException e) {
            return false;
        }
    }
}
