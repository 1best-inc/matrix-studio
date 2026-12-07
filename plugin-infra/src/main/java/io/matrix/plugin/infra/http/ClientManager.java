package io.matrix.plugin.infra.http;

public interface ClientManager extends GraphqlClient {

    ExecuteGqlReq of(String apiName);

    ExecuteGqlReq of(String group, String apiName);

    <T> T createClient(Class<T> clazz);
}
