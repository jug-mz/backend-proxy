package de.jugmz.mobilizon;

import de.jugmz.mobilizon.model.Event;
import de.jugmz.mobilizon.model.Group;
import io.smallrye.graphql.client.typesafe.api.GraphQLClientApi;
import io.smallrye.graphql.client.typesafe.api.NestedParameter;
import org.eclipse.microprofile.graphql.Name;
import org.eclipse.microprofile.graphql.NonNull;
import org.eclipse.microprofile.graphql.Query;

import java.util.UUID;

@GraphQLClientApi(configKey = "mobilizon-events")
public interface MobilizonClient {

    /**
     * Mobilizon paginates organizedEvents and returns only 10 elements unless a limit is given.
     */
    @Query(value = "group")
    Group group(@Name("preferredUsername") @NonNull String preferredUsername,
                @NestedParameter("organizedEvents") @Name("limit") int limit);

    @Query(value = "event")
    Event event(@Name("uuid") @NonNull UUID uuid);

}
