package com.paynestsystem.routing;

import com.paynestsystem.domain.Transaction;

public interface RoutingEngine {

    RouteDecision route(Transaction transaction);
}