package com.doj0.repository;

import java.util.Map;

public interface FileRepository<ID, T> {

    Map<ID, T> loadInstances();

    void saveInstances(Map<ID, T> instances);
}
