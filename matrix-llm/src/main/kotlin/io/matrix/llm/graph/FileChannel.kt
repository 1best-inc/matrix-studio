package io.matrix.llm.graph

import org.bsc.langgraph4j.state.Channel
import org.bsc.langgraph4j.state.Reducer
import org.bsc.langgraph4j.utils.CollectionsUtils.mergeMap
import java.util.*
import java.util.function.Supplier

class FileChannel : Channel<Map<String, String>> {

    private val reducer: Reducer<Map<String, String>> = Reducer { map1, map2 ->
        mergeMap(map1, map2) { _, v2 -> v2 }
    }

    override fun getReducer(): Optional<Reducer<Map<String, String>>> = Optional.of(reducer)

    override fun getDefault(): Optional<Supplier<Map<String, String>>> = Optional.of(Supplier { mapOf() })
}