run:
	./mvnw spring-boot:run

test:
	./mvnw test

spotless-check:
	./mvnw spotless::check

spotless-apply:
	./mvnw spotless::apply

decrypt-credentials-nexus:
	AWS_PROFILE=sandbox.orionbus.net helm credentials decrypt -i charts/deployments/nexus/credentials.yaml

decrypt-credentials-ember:
	AWS_PROFILE=sandbox.orionbus.net helm credentials decrypt -i charts/deployments/ember/credentials.yaml

decrypt-credentials-forge:
	AWS_PROFILE=sandbox.orionbus.net helm credentials decrypt -i charts/deployments/forge/credentials.yaml

decrypt-credentials-solace:
	AWS_PROFILE=sandbox.orionbus.net helm credentials decrypt -i charts/deployments/solace/credentials.yaml

decrypt-credentials-quill:
	AWS_PROFILE=sandbox.orionbus.net helm credentials decrypt -i charts/deployments/quill/credentials.yaml

decrypt-credentials-canary:
	AWS_PROFILE=canary.orionbus.net helm credentials decrypt -i charts/deployments/canary/credentials.yaml

encrypt-credentials-nexus:
	AWS_PROFILE=sandbox.orionbus.net helm credentials encrypt -i charts/deployments/nexus/credentials.yaml

encrypt-credentials-ember:
	AWS_PROFILE=sandbox.orionbus.net helm credentials encrypt -i charts/deployments/ember/credentials.yaml

encrypt-credentials-forge:
	AWS_PROFILE=sandbox.orionbus.net helm credentials encrypt -i charts/deployments/forge/credentials.yaml

encrypt-credentials-solace:
	AWS_PROFILE=sandbox.orionbus.net helm credentials encrypt -i charts/deployments/solace/credentials.yaml

encrypt-credentials-quill:
	AWS_PROFILE=sandbox.orionbus.net helm credentials encrypt -i charts/deployments/quill/credentials.yaml

encrypt-credentials-canary:
	AWS_PROFILE=canary.orionbus.net helm credentials encrypt -i charts/deployments/canary/credentials.yaml