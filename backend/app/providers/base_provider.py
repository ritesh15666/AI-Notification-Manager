from abc import ABC, abstractmethod
from typing import List, Dict, Any

class BaseMonitoringProvider(ABC):
    @property
    @abstractmethod
    def provider_name(self) -> str:
        pass

    @property
    @abstractmethod
    def is_configured(self) -> bool:
        pass

    @abstractmethod
    def search_candidates(self, protected_image_record: Any) -> List[Dict[str, Any]]:
        """
        Searches authorized monitoring sources / feeds for potential image reuse candidates.
        Never bypasses platform restrictions or scrapes private accounts.
        """
        pass
