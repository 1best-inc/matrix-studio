package io.matrix.plugin.infra.user.client;

import io.matrix.plugin.infra.user.dto.LoginDTO;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface LoginRpcClient {
    @POST("/user/v1/userApi/getCurrentUserIdentity")
    Call getCurrentUserIdentity(@Header("x-bw-us-auth-personal-access-token") String var1, @Body LoginDTO var2);

    @POST("/user/v1/userApi/currUserFullInfo")
    Call getCurrUserFullInfo(@Header("x-bw-us-auth-personal-access-token") String var1, @Body LoginDTO var2);
}
