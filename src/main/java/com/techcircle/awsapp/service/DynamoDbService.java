package com.techcircle.awsapp.service;

import com.techcircle.awsapp.config.AwsProperties;
import com.techcircle.awsapp.model.Item;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.PageIterable;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.DescribeTableRequest;
import software.amazon.awssdk.services.dynamodb.model.DescribeTableResponse;
import software.amazon.awssdk.services.dynamodb.model.TableStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Wraps both the raw DynamoDbClient (for the health check / describe-table
 * call) and the DynamoDbEnhancedClient (for actual item reads/writes mapped
 * to the {@link Item} bean). This is the pattern to follow for any future
 * domain object: define a @DynamoDbBean class, then a table() lookup here.
 */
@Service
public class DynamoDbService {

    // Caps how many items the demo "list" endpoint scans/returns, since a
    // full unbounded Scan is something you should never do against a real
    // production table.
    private static final int MAX_SCAN_ITEMS = 25;

    private final DynamoDbClient dynamoDbClient;
    private final AwsProperties awsProperties;
    private final DynamoDbTable<Item> itemTable;

    public DynamoDbService(DynamoDbClient dynamoDbClient,
                            DynamoDbEnhancedClient enhancedClient,
                            AwsProperties awsProperties) {
        this.dynamoDbClient = dynamoDbClient;
        this.awsProperties = awsProperties;
        // Building this table reference is purely local (no AWS call happens
        // here), so it's safe even before aws.dynamodb.table-name is set —
        // the actual validation/error happens when an operation runs.
        String configuredTableName = awsProperties.getDynamodb().getTableName();
        String tableNameForSchema = (configuredTableName == null || configuredTableName.isBlank())
                ? "unconfigured-table"
                : configuredTableName;
        this.itemTable = enhancedClient.table(tableNameForSchema, TableSchema.fromBean(Item.class));
    }

    public Item putItem(String id, String data) {
        requireTableName();
        Item item = new Item();
        item.setSampleId(id);
        item.setData(data);
        itemTable.putItem(item);
        return item;
    }

    public Optional<Item> getItem(String id) {
        requireTableName();
        Key key = Key.builder().partitionValue(id).build();
        return Optional.ofNullable(itemTable.getItem(key));
    }

    public List<Item> listItems() {
        requireTableName();
        List<Item> items = new ArrayList<>();
        PageIterable<Item> pages = itemTable.scan();
        for (Item item : pages.items()) {
            items.add(item);
            if (items.size() >= MAX_SCAN_ITEMS) {
                break;
            }
        }
        return items;
    }

    /**
     * Cheap connectivity check used by the health indicator: describes the
     * configured table and returns its status. Throws if the table is
     * unreachable, missing, or misconfigured.
     */
    public TableStatus checkConnectivityAndGetStatus() {
        String tableName = requireTableName();
        DescribeTableResponse response = dynamoDbClient.describeTable(
                DescribeTableRequest.builder()
                        .tableName(tableName)
                        .build());
        return response.table().tableStatus();
    }

    private String requireTableName() {
        return requireTableNameStatic(awsProperties);
    }

    private static String requireTableNameStatic(AwsProperties awsProperties) {
        String tableName = awsProperties.getDynamodb().getTableName();
        if (tableName == null || tableName.isBlank()) {
            throw new IllegalStateException(
                    "aws.dynamodb.table-name is not configured. Set AWS_DYNAMODB_TABLE_NAME or update application.yml.");
        }
        return tableName;
    }
}
