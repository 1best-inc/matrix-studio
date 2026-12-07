package io.matrix.plugin.infra.http;

import io.matrix.plugin.infra.BizException;
import io.matrix.plugin.infra.Result;
import retrofit2.Call;
import retrofit2.Response;
import retrofit2.http.Body;
import retrofit2.http.POST;

import java.io.IOException;
import java.util.List;
import java.util.function.Function;

public interface GraphqlClient {

    @POST("/gql/executeGraphQl")
    Call<Result> execute(@Body ExecuteGqlReq req);

    default Result executeSync(ExecuteGqlReq req) {
        Call<Result> call = execute(req);
        try {
            Response<Result> response = call.execute();
            return response.body();
        } catch (IOException e) {
            return Result.ofFailure(e.getMessage());
        }
    }

    default <T> T executeOne(ExecuteGqlReq req, String queryName, Class<T> clazz) {
        Call<Result> call = execute(req);
        try {
            Response<Result> response = call.execute();
            Result result = response.body();
            return result.getData(queryName, clazz);
        } catch (IOException e) {
            throw new BizException("", e.getMessage());
        }
    }

    default <T, R> R executeOne(ExecuteGqlReq req, String queryName, Class<T> clazz, Function<T, R> mapper) {
        Call<Result> call = execute(req);
        try {
            Response<Result> response = call.execute();
            Result result = response.body();
            T data = result.getData(queryName, clazz);
            return mapper.apply(data);
        } catch (IOException e) {
            throw new BizException("", e.getMessage());
        }
    }

    default <T> List<T> executeList(ExecuteGqlReq req, String queryName, Class<T> clazz) {
        Call<Result> call = execute(req);
        try {
            Response<Result> response = call.execute();
            Result result = response.body();
            return result.getList(queryName, clazz);
        } catch (IOException e) {
            throw new BizException("", e.getMessage());
        }
    }

    default <T, R> List<R> executeList(ExecuteGqlReq req, String queryName, Class<T> clazz, Function<T, R> mapper) {
        Call<Result> call = execute(req);
        try {
            Response<Result> response = call.execute();
            Result result = response.body();
            List<T> list = result.getList(queryName, clazz);
            return list.stream().map(mapper).toList();
        } catch (IOException e) {
            throw new BizException("", e.getMessage());
        }
    }
}
