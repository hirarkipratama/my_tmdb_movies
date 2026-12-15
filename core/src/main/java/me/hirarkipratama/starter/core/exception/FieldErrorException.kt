package me.hirarkipratama.starter.core.exception

class FieldErrorException(val errorFields: List<Pair<Int, Int>>) : Exception()