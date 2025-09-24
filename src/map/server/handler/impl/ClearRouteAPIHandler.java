package src.map.server.handler.impl;

import src.map.server.handler.APIRouteHandler;
import spark.Request;
import spark.Response;

import static src.map.utils.Constants.ROUTE_LIST;


public class ClearRouteAPIHandler extends APIRouteHandler {


    @Override
    protected Object parseRequestParams(Request request) {
        return null;
    }

    @Override
    protected Object processRequest(Object requestParams, Response response) {
        ROUTE_LIST.clear();
        return true;
    }
}
