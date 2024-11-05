# How to update keystores

The Direct Trust Tool (DTT) is used to generate new keystores, check the [README](README.md) for more information.

This guide explains how to update all projects after the generation of new keystores.

Make sure to finish all steps before making changes to develop.

## 1. [XML Signature](../xml-signature)

- Update the keystores in the folder `src/test/resources/direct-trust`.
- Update the signature of the `configuration-anonymized` and `evoting-print.xml` files in the folder `src/test/resources/`.

## 2. [Data Integration Service (DIS)](https://gitit.post.ch/projects/EVOTINGECOSYSTEM/repos/data-integration-service/)

- Update the keystore in the folder `testdata/direct-trust`.
- Update the signature of the `configuration-anonymized` files in the folder `tesdata/<ELECTION_NAME>/output`.

  The DIS can be used to update the signature of the `configuration-anonymized`.
  Run the application with the updated keystore.
  Check the [README](https://gitit.post.ch/projects/EVOTINGECOSYSTEM/repos/data-integration-service/browse/README.md) for more information.

## 3. [Testdata](https://gitit.post.ch/projects/EVOTINGECOSYSTEM/repos/testdata/)

- Update the keystores in the folder `direct-trust`.
- Update the signature of the `configuration-anonymized` files in the folder `data-integration-service/<ELECTION_NAME>/output`.

  The [XML signature tool](../xml-signature) can be used to update the signature of the `configuration-anonymized` using the new keystores.
  Check the [README](../xml-signature/README.md) for more information.

## 4. [Infrastructure](https://gitit.post.ch/projects/EVOTINGECOSYSTEM/repos/infrastructure/)

- Update the keystores and passwords in the file `kubernetes/local/resources/secrets.txt`.

## 5. [Verifier](https://gitit.post.ch/projects/EVOTINGECOSYSTEM/repos/verifier/)

- Update the keystore in the folder `datasets/direct-trust`.
- Update the zip files and folders `context`, `setup` and `tally` in the folder `datasets`.

  Launch an e2e with all the changes of the previous steps, collect the Verifier datasets and commit them.

## 6. [Gopass](https://eva.pnet.ch/gitea/evs/ev-dev)

**This change will affect all [e-voting/k8s/develop](https://jenkinsevoting.tools.pnet.ch/job/e-voting/view/k8s/job/k8s/job/develop/) jobs.**

- Update the keystores and passwords in `ev-dev/itdev`.

  Before and after editing the secrets run the following command.
  ````shell
  gopass sync
  ````
  To edit the secrets run the following command.
  ````shell
  gopass edit ev-dev/itdet
  ````