package org.yolearn.personnelservice.config;

import graphql.schema.Coercing;
import graphql.schema.CoercingParseLiteralException;
import graphql.schema.CoercingParseValueException;
import graphql.schema.CoercingSerializeException;
import graphql.schema.GraphQLScalarType;
//import org.springframework.boot.autoconfigure.graphql.GraphQlSourceBuilderCustomizer;
import org.springframework.boot.graphql.autoconfigure.GraphQlSourceBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;

@Configuration
public class GraphQlScalarConfig {

    @Bean
    public GraphQlSourceBuilderCustomizer sourceBuilderCustomizer() {
        return (builder) ->
                builder.configureRuntimeWiring(wiringBuilder ->
                        wiringBuilder.scalar(uploadScalar())
                );
    }

    private GraphQLScalarType uploadScalar() {
        return GraphQLScalarType.newScalar()
                .name("Upload")
                .description("A file upload scalar")
                .coercing(new Coercing<Object, Object>() {
                    @Override
                    public @NonNull Object serialize(@NonNull Object dataFetcherResult)
                            throws CoercingSerializeException {
                        throw new CoercingSerializeException(
                                "Upload scalar cannot be serialized"
                        );
                    }

                    @Override
                    public @NonNull Object parseValue(@NonNull Object input)
                            throws CoercingParseValueException {
                        return input;
                    }

                    @Override
                    public @NonNull Object parseLiteral(@NonNull Object input)
                            throws CoercingParseLiteralException {
                        throw new CoercingParseLiteralException(
                                "Upload scalar cannot be parsed from literals"
                        );
                    }
                })
                .build();
    }
}

//package org.yolearn.personnelservice.config;
//
//import graphql.schema.Coercing;
//import graphql.schema.CoercingParseLiteralException;
//import graphql.schema.CoercingParseValueException;
//import graphql.schema.CoercingSerializeException;
//import graphql.schema.GraphQLScalarType;
////import org.springframework.boot.autoconfigure.graphql.GraphQlSourceBuilderCustomizer;
//import org.springframework.boot.graphql.autoconfigure.GraphQlSourceBuilderCustomizer;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//@Configuration
//public class GraphQlScalarConfig {
//
//    @Bean
//    public GraphQlSourceBuilderCustomizer sourceBuilderCustomizer() {
//        return (builder) ->
//                builder.configureRuntimeWiring(wiringBuilder ->
//                        wiringBuilder.scalar(uploadScalar())
//                );
//    }
//
//    private GraphQLScalarType uploadScalar() {
//        return GraphQLScalarType.newScalar()
//                .name("Upload")
//                .description("A file upload scalar")
//                .coercing(new Coercing<Object, Object>() {
//                    @Override
//                    public Object serialize(Object dataFetcherResult) throws CoercingSerializeException {
//                        throw new CoercingSerializeException("Upload scalar cannot be serialized");
//                    }
//
//                    @Override
//                    public Object parseValue(Object input) throws CoercingParseValueException {
//                        // Spring GraphQL gère automatiquement MultipartFile
//                        return input;
//                    }
//
//                    @Override
//                    public Object parseLiteral(Object input) throws CoercingParseLiteralException {
//                        throw new CoercingParseLiteralException("Upload scalar cannot be parsed from literals");
//                    }
//                })
//                .build();
//    }
//}