.PHONY: test load-test
test:
	kubectl kuttl test --start-kind=false ./kuttl/test --config=./kuttl/kuttl-test.yaml && echo "test successfully done!" || (kubectl logs -n glasskube-system deployments/glasskube-operator; exit 1)

load-test:
	kubectl kuttl test --start-kind=false ./kuttl/load --config=./kuttl/kuttl-load-test.yaml && echo "load test successfully done!" || (kubectl logs -n glasskube-system deployments/glasskube-operator; exit 1)
