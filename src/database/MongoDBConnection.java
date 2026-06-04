package database;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class MongoDBConnection {

    private static final String URL =
            "mongodb://localhost:27017";

    private static MongoDatabase database;

    public static MongoDatabase connect() {

        if (database == null) {

            MongoClient client = MongoClients.create(URL);

            database =
                    client.getDatabase("smart_parking_system");

            System.out.println("MongoDB Connected Successfully");
        }

        return database;
    }
}