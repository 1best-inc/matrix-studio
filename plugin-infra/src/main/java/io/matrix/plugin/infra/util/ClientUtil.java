package io.matrix.plugin.infra.util;

import retrofit2.Call;
import retrofit2.Response;

import java.net.UnknownHostException;
import java.util.concurrent.CompletableFuture;

public class ClientUtil {

    public static final <T> T get(Call<T> call) {
        try {
            Response<T> response = call.execute();
            if (!response.isSuccessful()) {
                throw new RuntimeException("Failed to call service: " + response.errorBody().string());
            }
            T body = response.body();
            if (body == null) {
                throw new RuntimeException("Response body is null");
            }
            return body;
        } catch (UnknownHostException e) {
            throw new RuntimeException("Failed to call service: " + e.getMessage());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static final <T> CompletableFuture<T> getAsync(Call<T> call) {
        CompletableFuture future = new CompletableFuture();
        call.enqueue(new retrofit2.Callback<T>() {
            public void onResponse(Call<T> call, Response<T> response) {
                if (response.isSuccessful()) {
                    future.complete(response.body());
                } else {
                    future.completeExceptionally(new RuntimeException("Failed to call service: " + response.errorBody()));
                }
            }

            public void onFailure(Call<T> call, Throwable t) {
                future.completeExceptionally(t);
            }
        });
        return future;
    }
}
