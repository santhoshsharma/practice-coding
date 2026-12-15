package com.example.cart.infra;

import java.util.Map;
import java.util.Optional;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import com.example.cart.model.CartLine;
import com.example.cart.model.ShoppingCart;
import com.example.cart.service.CartRepository;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.CreateTableRequest;
import software.amazon.awssdk.services.dynamodb.model.DescribeTableRequest;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.ProvisionedThroughput;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;
import software.amazon.awssdk.services.dynamodb.model.ResourceNotFoundException;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;
import software.amazon.awssdk.services.dynamodb.model.GetItemRequest;
import software.amazon.awssdk.services.dynamodb.model.AttributeDefinition;

@Repository
public class DynamoCartRepository implements CartRepository {
    private final DynamoDbClient dynamoDb;
    private final String tableName;
    private final boolean localEndpoint;

    public DynamoCartRepository(
            DynamoDbClient dynamoDb,
            @Value("${app.dynamodb.table:shopping-carts}") String tableName,
            @Value("${app.dynamodb.endpoint:}") String endpoint) {
        this.dynamoDb = dynamoDb;
        this.tableName = tableName;
        this.localEndpoint = !endpoint.isBlank();
    }

    @PostConstruct
    void createLocalTableIfNeeded() {
        if (!localEndpoint) {
            return;
        }
        try {
            dynamoDb.describeTable(DescribeTableRequest.builder().tableName(tableName).build());
        } catch (ResourceNotFoundException missing) {
            dynamoDb.createTable(CreateTableRequest.builder()
                    .tableName(tableName)
                    .attributeDefinitions(AttributeDefinition.builder()
                            .attributeName("cartId").attributeType(ScalarAttributeType.S).build())
                    .keySchema(KeySchemaElement.builder().attributeName("cartId").keyType(KeyType.HASH).build())
                    .provisionedThroughput(ProvisionedThroughput.builder()
                            .readCapacityUnits(5L).writeCapacityUnits(5L).build())
                    .build());
        } catch (SdkException failure) {
            throw new IllegalStateException("Could not check the local DynamoDB table " + tableName, failure);
        }
    }

    @Override
    public Optional<ShoppingCart> findById(String cartId) {
        var response = dynamoDb.getItem(GetItemRequest.builder()
                .tableName(tableName)
                .key(Map.of("cartId", AttributeValue.builder().s(cartId).build()))
                .consistentRead(true)
                .build());
        var storedItems = response.item().get("items");
        if (storedItems == null) {
            return Optional.empty();
        }
        var items = storedItems.l().stream().map(AttributeValue::m).map(attributes -> new CartLine(
                attributes.get("productId").s(),
                attributes.get("name").s(),
                new java.math.BigDecimal(attributes.get("unitPrice").n()),
                Integer.parseInt(attributes.get("quantity").n()))).toList();
        return Optional.of(new ShoppingCart(cartId, items));
    }

    @Override
    public void save(ShoppingCart cart) {
        dynamoDb.putItem(PutItemRequest.builder()
                .tableName(tableName)
                .item(Map.of(
                        "cartId", AttributeValue.builder().s(cart.cartId()).build(),
                        "items", AttributeValue.builder().l(cart.items().stream().map(item ->
                                AttributeValue.builder().m(Map.of(
                                        "productId", AttributeValue.builder().s(item.productId()).build(),
                                        "name", AttributeValue.builder().s(item.name()).build(),
                                        "unitPrice", AttributeValue.builder().n(item.unitPrice().toPlainString()).build(),
                                        "quantity", AttributeValue.builder().n(Integer.toString(item.quantity())).build()))
                                        .build()).toList()).build()))
                .build());
    }
}
