#!/usr/bin/env python3

import sys
import json
from botocore.vendored import requests
import boto3
import json
import time
import datetime
import uuid
import configparser
import os
from botocore.exceptions import *

# Functions
# Setup environmnet per provided input
def setup(env, settings):
	if env is None:
		return None

	env = env.lower()
	setup = True
	if env == 'int':
		settings['inttraHost'] = 'https://api-alpha.inttra.com'
		settings['authClientId'] = '/inttra/int/oceanschedules/admin/authclientid'
		settings['authClientSecret'] = '/inttra/int/oceanschedules/admin/authclientsecret'
	elif env == 'qa':
		settings['inttraHost'] = 'https://api-beta.inttra.com'
		settings['authClientId'] = '/inttra2/qa/oceanschedules/admin/authclientid'
		settings['authClientSecret'] = '/inttra2/qa/oceanschedules/admin/authclientsecret'
	elif env == 'stress':
		settings['inttraHost'] = 'https://api-gamma.inttra.com'
		settings['authClientId'] = '/inttra2/stress/oceanschedules/admin/authclientid'
		settings['authClientSecret'] = '/inttra2/stress/oceanschedules/admin/authclientsecret'
	elif env == 'cvt':
		settings['inttraHost'] = 'https://api-test.inttra.com'
		settings['authClientId'] = '/inttra2/cvt/oceanschedules/admin/authclientid'
		settings['authClientSecret'] = '/inttra2/cvt/oceanschedules/admin/authclientsecret'
	elif env == 'prod':
		settings['inttraHost'] = 'https://api.inttra.com'
		settings['authClientId'] = '/inttra2/prod/oceanschedules/admin/authclientid'
		settings['authClientSecret'] = '/inttra2/prod/oceanschedules/admin/authclientsecret'
	else:
		setup = False
	return setup

def getAccessToken(ssm, tokenUrl, clientId, clientSecret):
	try:
		authClientIdSSM = ssm.get_parameter(Name=clientId, WithDecryption=True)
		authClientSecretSSM = ssm.get_parameter(Name=clientSecret, WithDecryption=True)

		if (authClientIdSSM is None or authClientIdSSM['Parameter']['Value'] is None or
		    authClientSecretSSM is None or authClientSecretSSM['Parameter']['Value'] is None):
			print('Could not resolve SSM parameters')
			return None

		authClientId = authClientIdSSM['Parameter']['Value']
		authClientSecret = authClientSecretSSM['Parameter']['Value']
		tokenHeaders = {'Accept': 'application/json', 'client_id': authClientId,'client_secret': authClientSecret,'grant_type': 'client_credentials'}

		tokenResponse = requests.get(tokenUrl, headers=tokenHeaders)

		if tokenResponse.status_code != 200:
			print('Failed token request\nHTTP Status Code: {}\nHTTP Response: {}\n'.format(tokenResponse.status_code , str(tokenResponse)))
			return None

		if tokenResponse is None:
			print('No response from token request')
			return None

		tokenObject = tokenResponse.json()
		return tokenObject['access_token']

	except ValueError as err:
		print('ValueError')
		print('ValueError: {0}'.format(err))
	except requests.exceptions.HTTPError as err:
		print('HTTPError', err)
	except TimeoutError as err:
		print('Timeout: ', err)
	except ConnectionError as err:
		print('ConnectionError: ', err)
	except requests.exceptions.RequestException as err:
		print('RequestException: {0}'.format(err))
	except ClientError as err:
		print('SSM Exception: {}\n'.format(err))
	return None


def startOsStaging(accessToken, stagingUrl):
	headers = {'Content-type': 'application/json', 'Accept': 'application/json', 'Authorization': accessToken }
	try:
		response = requests.post(stagingUrl, headers=headers)

		if response.status_code != 200:
			print('Failed to start OS Staging Process\nHTTP Status Code: {}\nHTTP Response: {}\n'.format(response.status_code , str(response)))
			return None

		if response is None:
			print('No response from Start OS Staging')
			return None

		return response
	except ValueError as err:
		print('ValueError')
		print('ValueError: {0}'.format(err))
	except requests.exceptions.HTTPError as err:
		print('HTTPError', err)
	except TimeoutError as err:
		print('Timeout: ', err)
	except ConnectionError as err:
		print('ConnectionError: ', err)
	except requests.exceptions.RequestException as err:
		print('RequestException: {0}'.format(err))
	return None

def lambda_handler(event, context):
	# Main
	ssmClient = boto3.client('ssm', region_name = 'us-east-1')

	settings = {}
	settings['authPath'] = '/auth'
	settings['osStartStagingPath'] = '/oceanschedules/process-maintenance/staging/start'
	settings['inttraHost'] = None
	settings['authClientId'] = None
	settings['authClientSecret'] = None

	targetEnv = os.getenv("ENV")
	if not setup(targetEnv, settings):
		result = 'FAILED: Invalid environment setting: \'{}\''.format(targetEnv)
		print(result)
		return result

	authUrl = settings['inttraHost'] + settings['authPath']
	accessToken = getAccessToken(ssmClient, authUrl , settings['authClientId'], settings['authClientSecret'])
	if accessToken is None:
		result = 'FAILED: Could not retrieve access token'
		print(result)
		return result

	stagingUrl = settings['inttraHost'] + settings['osStartStagingPath']
	response = startOsStaging(accessToken, stagingUrl)
	if response is None:
		result = 'FAILED: Did not start OS Staging'
		print(result)
		return result

	print('OS Start Staging Response {}'.format(response.json()))
	result = 'COMPLETED: Start OS Staging'
	print(result)
	return result